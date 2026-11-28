# Chuẩn mực Hibernate Session Filters & Dynamic Search

Tài liệu RAG này hướng dẫn cách áp dụng cơ chế **Hibernate Session Filters** ngầm và **Dynamic Search / Phân trang** theo chuẩn Enterprise.

---

## 1. Mẫu Code Chuẩn từ Giảng viên (Reference Pattern 1)

```java
@Override
public List<SecurityTestTemplate> getSecurityTestList(String query, Integer lowerLimit, Integer upperLimit,
        String orderBy, String orderType, String appId, String userAppId) {
    logger.info("Query for FIQL:{}", query);
    enableFilter(appId, userAppId);
    return search(query, upperLimit, lowerLimit, orderBy, orderType);
}

private void enableFilter(String appId, String userAppId) {
    Session session = (Session) getEntityManager().getDelegate();
    if (userAppId != null) {
        session.enableFilter("filterTestByUserAppId").setParameter(USERAPP_ID, userAppId);
    } else {
        session.enableFilter("filterTestByApplicationId").setParameter(APP_ID, appId);
    }
}
```

---

## 2. Bản chất Kỹ thuật của Hibernate Session Filter

### Tại sao dùng Session Filter thay vì mệnh đề WHERE thủ công?
1. **Lọc ngầm trong suốt (Transparent Query Filtering)**: Khi một Filter được kích hoạt trên Hibernate `Session`, **MỌI truy vấn** (HQL, Criteria, JPQL, findByPk, lazy loading) trên Entity đó đều tự động được chèn thêm điều kiện SQL tương ứng.
2. **Bảo mật đa người dùng (Multi-tenant & Context Security)**: Ngăn chặn triệt để nguy cơ rò rỉ dữ liệu giữa các người dùng (`userAppId`), phòng ban hoặc ứng dụng (`appId`) mà lập trình viên không cần nhớ thêm `AND appId = :appId` trong từng câu HQL.
3. **Quản lý Soft-delete tự động**: Tự động lọc các bản ghi `DELETED = 0 AND ACTIVE = 1` trên toàn bộ phiên làm việc.

---

## 3. Khai báo `@FilterDef` và `@Filter` trên Entity

```java
package com.company.project.entity;

import jakarta.persistence.*;
import org.hibernate.annotations.Filter;
import org.hibernate.annotations.FilterDef;
import org.hibernate.annotations.ParamDef;

@Entity
@Table(name = "documents")
// 1. Định nghĩa bộ lọc lọc theo appId (Workflows / Applications)
@FilterDef(
    name = "filterDocumentByAppId",
    parameters = @ParamDef(name = "appId", type = String.class)
)
@Filter(
    name = "filterDocumentByAppId",
    condition = "app_detail_fk = :appId"
)
// 2. Định nghĩa bộ lọc dữ liệu đang hoạt động (Soft-deleted filter)
@FilterDef(
    name = "filterDocumentActive",
    defaultCondition = "deleted = 0 AND active = 1"
)
@Filter(
    name = "filterDocumentActive"
)
public class Document {
    @Id
    private String id;

    @Column(name = "app_detail_fk")
    private String appId;

    private Boolean deleted = false;
    private Boolean active = true;

    // Getters and Setters...
}
```

---

## 4. Kích hoạt Bộ lọc trong Tầng DAO hoặc Service

```java
// Trong DAO kế thừa từ HibernateGenericDao
@Override
public List<Document> getDoc(String query, Integer lowerLimit, Integer upperLimit, String orderBy, String orderType, String appId) {
    logger.info("Executing getDoc: query={}, lowerLimit={}, upperLimit={}, orderBy={}, orderType={}, appId={}",
            query, lowerLimit, upperLimit, orderBy, orderType, appId);
    
    // Kích hoạt bộ lọc phiên làm việc
    if (appId != null && !appId.trim().isEmpty()) {
        enableFilter("filterDocumentByAppId", MessageConstants.APP_ID, appId);
    }
    
    // Luôn chỉ lấy tài liệu active chưa bị xóa mềm
    enableFilter("filterDocumentActive", null, null);
    
    // Thực hiện truy vấn tìm kiếm phân trang
    return search(query, lowerLimit, upperLimit, orderBy, orderType);
}
```

---

## 5. Triển khai Hàm `search(query, lowerLimit, upperLimit, orderBy, orderType)`

Hàm `search` tổng quát tại `HibernatePaginationSortingDao`:

```java
@Override
public List<Entity> search(String query, Integer lowerLimit, Integer upperLimit, String orderBy, String orderType) {
    logger.info("Search with FIQL: query={}, offset={}, limit={}, orderBy={}, orderType={}",
            query, lowerLimit, upperLimit, orderBy, orderType);

    CriteriaBuilder cb = entityManager.getCriteriaBuilder();
    CriteriaQuery<Entity> cq = cb.createQuery(entityClass);
    Root<Entity> root = cq.from(entityClass);

    // Xử lý vị trí phân trang an toàn
    int offset = (lowerLimit != null && lowerLimit >= 0) ? lowerLimit : 0;
    int limit = (upperLimit != null && upperLimit > 0) ? upperLimit : 20;

    // Xây dựng mệnh đề Order an toàn chống SQL Injection
    String sortColumn = (orderBy != null && !orderBy.isBlank()) ? orderBy : "id";
    String sortDir = (orderType != null && !orderType.isBlank()) ? orderType : "asc";

    if (isValidIdentifier(sortColumn)) {
        if ("desc".equalsIgnoreCase(sortDir)) {
            cq.orderBy(cb.desc(root.get(sortColumn)));
        } else {
            cq.orderBy(cb.asc(root.get(sortColumn)));
        }
    }

    // Tạo TypedQuery (Lúc này các Session Filter đã kích hoạt sẽ tự động chèn vào câu SQL cuối cùng)
    TypedQuery<Entity> typedQuery = entityManager.createQuery(cq);
    typedQuery.setFirstResult(offset);
    typedQuery.setMaxResults(limit);

    return typedQuery.getResultList();
}
```

---

## 6. Checklist Áp dụng cho Coding Agent

- [ ] Entity đã có annotation `@FilterDef` và `@Filter` (nếu cần lọc tenant, workflow `appId`, hoặc soft-delete).
- [ ] Lớp cha `IGenericDao` và `HibernateGenericDao` có `getSession()`, `enableFilter()`, `disableFilter()`.
- [ ] Phương thức truy vấn gọi `enableFilter(...)` trước khi gọi `search(...)` hoặc `createQuery(...)`.
- [ ] Mọi tham số `orderBy` đều được xác thực định dạng qua regex `^[a-zA-Z0-9_]+$` để chống SQL Injection.
