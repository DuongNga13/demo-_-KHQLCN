# Chuẩn mực Quản lý Tài liệu & MinIO Object Storage (Document & Soft Delete)

Tài liệu RAG này hướng dẫn cách xây dựng dịch vụ lưu trữ tài liệu tệp tin kết hợp giữa **MinIO Object Storage** (dữ liệu nhị phân) và **MySQL/PostgreSQL** (metadata & versioning).

---

## 1. Bản đồ Kiến trúc Lưu trữ

```mermaid
graph TD
    Client["Client / User"] --> REST["DocumentRest (/api/documents)"]
    REST --> SVC["DocumentServiceImpl"]
    
    subgraph Data_Separation["Nguyên tắc Phân tách Dữ liệu"]
        SVC -->|1. Stream file nhị phân| MINIO[("MinIO Object Storage<br/>(Bucket: documents)")]
        SVC -->|2. Lưu metadata & phiên bản| DAO["IDocumentDao"]
        DAO --> DB[("Database: documents table")]
    end
```

---

## 2. Các Quy tắc Bắt buộc khi Xử lý Tài liệu

1. **Phân tách Nhị phân & Metadata**:
   - Tệp nhị phân được lưu trữ an toàn trong MinIO Bucket `documents` theo cấu trúc đường dẫn: `{appId}/{uuid}.{ext}`.
   - Cơ sở dữ liệu quan hệ **tuyệt đối không lưu BLOB**, chỉ lưu metadata: `id` (UUID), `appId` (`APP_DETAIL_FK`), `name`, `path`, `version`, `deleted`, `active`, `owner`.
2. **Whitelist định dạng & Giới hạn ký tự**:
   - Whitelist định dạng: `PDF`, `XLSX`, `XLS`, `DOC`, `DOCX`, `JPG`, `JPEG`, `PNG`.
   - Độ dài tên file: Tối đa 50 ký tự (`<= 50`).
   - Ký tự đặc biệt: Tên file không được chứa ký tự lạ nguy hiểm hoặc path traversal (`..`, `/`, `\`).
3. **Quản lý Phiên bản Tự động (Auto-versioning)**:
   - Khi tải lên tệp mới trùng tên (`name`) trong cùng một `appId`:
     - Tự động tìm phiên bản mới nhất hiện tại.
     - Tăng phiên bản mới: `newVersion = currentVersion + 1.0`.
     - Vô hiệu hóa phiên bản cũ: `oldDoc.setActive(false)`.
     - Đánh dấu phiên bản mới: `newDoc.setActive(true)`.
4. **Vòng đời Xóa mềm & Khôi phục (Soft-delete Lifecycle)**:
   - **Xóa mềm (Soft Delete)**: Đánh dấu `deleted = true, active = false`. File vật lý trên MinIO được giữ nguyên để phục vụ kiểm toán (audit).
   - **Khôi phục (Restore)**: Đánh dấu `deleted = false, active = true`.

---

## 3. Cấu trúc Entity `Document.java`

```java
package com.company.project.entity;

import jakarta.persistence.*;
import org.hibernate.annotations.Filter;
import org.hibernate.annotations.FilterDef;
import org.hibernate.annotations.GenericGenerator;
import org.hibernate.annotations.ParamDef;

import java.io.Serializable;
import java.util.Date;

@Entity
@Table(name = "documents", indexes = {
        @Index(name = "idx_doc_app_id", columnList = "app_detail_fk"),
        @Index(name = "idx_doc_active_deleted", columnList = "active, deleted")
})
@FilterDef(name = "filterDocumentByAppId", parameters = @ParamDef(name = "appId", type = String.class))
@Filter(name = "filterDocumentByAppId", condition = "app_detail_fk = :appId")
@FilterDef(name = "filterDocumentActive", defaultCondition = "deleted = 0 AND active = 1")
@Filter(name = "filterDocumentActive")
public class Document implements Serializable {

    @Id
    @GeneratedValue(generator = "system-uuid")
    @GenericGenerator(name = "system-uuid", strategy = "uuid2")
    private String id;

    @Column(name = "app_detail_fk", nullable = false)
    private String appId;

    @Column(nullable = false, length = 100)
    private String name;

    @Column(nullable = false, length = 255)
    private String path;

    private String owner;
    private Double version = 1.0;
    private Boolean deleted = false;
    private Boolean active = true;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "created_time", updatable = false)
    private Date creationTime = new Date();

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "modified_time")
    private Date modificationTime = new Date();

    // Getters, Setters, Builders...
}
```

---

## 4. Triển khai Logic Versioning & Soft Delete trong Service

```java
@Override
@Transactional
public Document createDocument(String fileName, String appId, String filePath) {
    logger.info("Creating document record: name={}, appId={}", fileName, appId);
    
    // Kiểm tra trùng tên trong cùng appId
    List<Document> existingDocs = documentDao.getDocumentByNameAndAppId(fileName, appId);
    
    if (!existingDocs.isEmpty()) {
        Document latest = existingDocs.get(0); // Lấy bản ghi mới nhất
        return createDocumentWithNewVersion(fileName, appId, filePath, latest);
    }

    Document doc = new Document();
    doc.setName(fileName);
    doc.setAppId(appId);
    doc.setPath(filePath);
    doc.setVersion(1.0);
    doc.setActive(true);
    doc.setDeleted(false);
    return documentDao.create(doc);
}

@Override
@Transactional
public Document createDocumentWithNewVersion(String fileName, String appId, String filePath, Document oldDoc) {
    logger.info("Incrementing version for file: {}, currentVersion: {}", fileName, oldDoc.getVersion());
    
    // 1. Deactivate bản ghi cũ
    oldDoc.setActive(false);
    documentDao.update(oldDoc);

    // 2. Tạo bản ghi mới với version + 1.0
    Document newDoc = new Document();
    newDoc.setName(fileName);
    newDoc.setAppId(appId);
    newDoc.setPath(filePath);
    newDoc.setVersion(oldDoc.getVersion() + 1.0);
    newDoc.setActive(true);
    newDoc.setDeleted(false);
    return documentDao.create(newDoc);
}

@Override
@Transactional
public Map<String, String> delete(Map<String, String> idMap) {
    if (idMap == null || !idMap.containsKey("id") || idMap.get("id").isBlank()) {
        throw new ValidationException(MessageConstants.ID_FIELD_CANNOT_BE_EMPTY);
    }
    String id = idMap.get("id").trim();
    Document doc = documentDao.findByPk(id);
    if (doc == null || Boolean.TRUE.equals(doc.getDeleted())) {
        throw new ValidationException(String.format(MessageConstants.NO_RECORD_WITH_SUCH_ID, id));
    }
    
    // Xóa mềm: đánh dấu cờ
    doc.setDeleted(true);
    doc.setActive(false);
    documentDao.update(doc);

    return Map.of(
            MessageConstants.STATUS, MessageConstants.SUCCESS,
            MessageConstants.MESSAGE, MessageConstants.DOCUMENT_DELETED_SUCCESS
    );
}

@Override
@Transactional
public Map<String, String> restore(Map<String, String> idMap) {
    if (idMap == null || !idMap.containsKey("id") || idMap.get("id").isBlank()) {
        throw new ValidationException(MessageConstants.ID_FIELD_CANNOT_BE_EMPTY);
    }
    String id = idMap.get("id").trim();
    Document doc = documentDao.findByPk(id);
    if (doc == null) {
        throw new ValidationException(String.format(MessageConstants.NO_RECORD_WITH_SUCH_ID, id));
    }

    doc.setDeleted(false);
    doc.setActive(true);
    documentDao.update(doc);

    return Map.of(
            MessageConstants.STATUS, MessageConstants.SUCCESS,
            MessageConstants.MESSAGE, String.format(MessageConstants.DOCUMENT_RESTORED_SUCCESS, doc.getName())
    );
}
```

---

## 5. Checklist Áp dụng cho Coding Agent

- [ ] File nhị phân lưu trên MinIO, thông tin metadata lưu trong bảng `documents`.
- [ ] Bảng `documents` có cột `app_detail_fk` liên kết nghiệp vụ cha (`appId`).
- [ ] Xử lý tăng version `+1.0` và deactivate bản cũ khi tải lên file trùng tên trong cùng `appId`.
- [ ] Xóa mềm cập nhật `deleted=true, active=false`, không xóa vật lý trên MinIO.
- [ ] Tích hợp API restore nhận `Map<String, String>`.
