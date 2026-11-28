# Chuẩn mực Kiến trúc Generic Hibernate DAO Hierarchy

Tài liệu RAG này cung cấp kiến trúc, nguyên lý kế thừa và mã nguồn chuẩn của hệ thống **Generic Hibernate DAO 3 tầng** cho dự án Spring Boot Enterprise.

---

## 1. Sơ đồ Cây kế thừa (Inheritance Hierarchy)

```mermaid
classDiagram
    class IGenericDao~Pk, Entity~ {
        <<Interface>>
        +get(Pk id) Entity
        +findByPk(Pk id) Entity
        +getAll() List~Entity~
        +create(Entity entity) Entity
        +update(Entity entity) Entity
        +delete(Pk id)
        +getCount() Integer
        +getSession() Session
        +enableFilter(String filterName, String paramName, Object value)
        +enableFilter(String filterName, Map params)
        +disableFilter(String filterName)
    }

    class IPaginationSortingDao~Pk, Entity~ {
        <<Interface>>
        +findAllPaged(int page, int size, String sortBy, String direction) Page~Entity~
        +findAllSorted(String sortBy, String direction) List~Entity~
        +findByFieldPaged(String field, Object value, int page, int size, String sortBy, String direction) Page~Entity~
        +search(String query, Integer lowerLimit, Integer upperLimit, String orderBy, String orderType) List~Entity~
    }

    class IEntityDao {
        <<Interface>>
        +findSpecialBusinessCriteria() List~Entity~
    }

    class HibernateGenericDao~Pk, Entity~ {
        #EntityManager entityManager
        #Class~Entity~ entityClass
        +getSession() Session
        +findByPk(Pk id) Entity
        +create(Entity entity) Entity
        +update(Entity entity) Entity
        +delete(Pk id)
    }

    class HibernatePaginationSortingDao~Pk, Entity~ {
        +findAllPaged(...) Page~Entity~
        +search(...) List~Entity~
        #buildSort(String sortBy, String direction) Sort
        #isValidIdentifier(String name) boolean
    }

    class EntityDaoImpl {
        +EntityDaoImpl(EntityManager em)
    }

    IGenericDao <|-- IPaginationSortingDao
    IPaginationSortingDao <|-- IEntityDao
    HibernateGenericDao <|-- HibernatePaginationSortingDao
    HibernatePaginationSortingDao <|-- EntityDaoImpl
    IGenericDao <|.. HibernateGenericDao : implements
    IPaginationSortingDao <|.. HibernatePaginationSortingDao : implements
    IEntityDao <|.. EntityDaoImpl : implements
```

---

## 2. Nguyên tắc vàng của Tầng DAO (Golden Rules)

1. **Strict 3-Layer Isolation**:
   - Tầng Service **CHỈ ĐƯỢC PHÉP inject Interface DAO** (`I{Entity}Dao`), tuyệt đối KHÔNG inject `EntityManager`, `SimpleJpaRepository` hay class thực thi `HibernateGenericDao`.
2. **Kế thừa triệt để (DRY)**:
   - Các thao tác CRUD, phân trang, sắp xếp, tìm kiếm động đều đã có ở `HibernatePaginationSortingDao`. Class con (`{Entity}DaoImpl`) chỉ viết thêm các nghiệp vụ đặc thù mà lớp cha chưa có.
3. **Session Unwrap từ EntityManager**:
   - Sử dụng `(Session) entityManager.getDelegate()` để lấy trực tiếp Hibernate Session bản địa, phục vụ việc kích hoạt `@FilterDef` và Hibernate HQL nâng cao.
4. **Chống SQL/HQL Injection**:
   - Khi nhận tên cột sắp xếp (`sortBy`) hoặc trường tìm kiếm từ Client, bắt buộc kiểm tra qua `isValidIdentifier(String name)` (Regex `^[a-zA-Z0-9_]+$`) trước khi đưa vào mệnh đề `ORDER BY`.

---

## 3. Mã nguồn Chi tiết Lớp cha

### A. Interface `IGenericDao<Pk, Entity>`
```java
package com.company.project.dao;

import org.hibernate.Session;
import java.io.Serializable;
import java.util.List;
import java.util.Map;

public interface IGenericDao<Pk extends Serializable, Entity> {
    Entity get(Pk id);
    Entity findByPk(Pk id);
    List<Entity> getAll();
    Entity create(Entity entity);
    Entity update(Entity entity);
    void delete(Pk id);
    void deleteEntity(Entity entity);
    void saveOrUpdate(Entity entity);
    Integer getCount();

    // Hibernate Session & Filter Management
    Session getSession();
    void enableFilter(String filterName, String paramName, Object value);
    void enableFilter(String filterName, Map<String, Object> params);
    void disableFilter(String filterName);
}
```

### B. Interface `IPaginationSortingDao<Pk, Entity>`
```java
package com.company.project.dao;

import org.springframework.data.domain.Page;
import java.io.Serializable;
import java.util.List;

public interface IPaginationSortingDao<Pk extends Serializable, Entity> extends IGenericDao<Pk, Entity> {
    Page<Entity> findAllPaged(int page, int size, String sortBy, String direction);
    List<Entity> findAllSorted(String sortBy, String direction);
    Entity findByField(String fieldName, Object value);
    List<Entity> findByFieldList(String fieldName, Object value);
    Page<Entity> findByFieldPaged(String fieldName, Object value, int page, int size, String sortBy, String direction);
    
    // FIQL / Specification dynamic search with limits
    List<Entity> search(String query, Integer lowerLimit, Integer upperLimit, String orderBy, String orderType);
}
```

### C. Lớp triển khai `HibernateGenericDao<Pk, Entity>`
```java
package com.company.project.dao.hibernateDao;

import com.company.project.common.MessageConstants;
import com.company.project.common.exception.ValidationException;
import com.company.project.dao.IGenericDao;
import jakarta.persistence.EntityManager;
import org.hibernate.Filter;
import org.hibernate.Session;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.Serializable;
import java.util.List;
import java.util.Map;

public abstract class HibernateGenericDao<Pk extends Serializable, Entity> implements IGenericDao<Pk, Entity> {

    protected final Logger logger = LoggerFactory.getLogger(getClass());
    protected final Class<Entity> entityClass;
    protected final EntityManager entityManager;

    public HibernateGenericDao(Class<Entity> entityClass, EntityManager entityManager) {
        this.entityClass = entityClass;
        this.entityManager = entityManager;
    }

    @Override
    public Session getSession() {
        return (Session) entityManager.getDelegate();
    }

    @Override
    public void enableFilter(String filterName, String paramName, Object value) {
        Session session = getSession();
        if (session != null) {
            Filter filter = session.enableFilter(filterName);
            if (paramName != null && value != null) {
                filter.setParameter(paramName, value);
            }
        }
    }

    @Override
    public void enableFilter(String filterName, Map<String, Object> params) {
        Session session = getSession();
        if (session != null) {
            Filter filter = session.enableFilter(filterName);
            if (params != null) {
                params.forEach(filter::setParameter);
            }
        }
    }

    @Override
    public void disableFilter(String filterName) {
        Session session = getSession();
        if (session != null) {
            session.disableFilter(filterName);
        }
    }

    @Override
    public Entity findByPk(Pk id) {
        if (id == null) {
            throw new ValidationException(MessageConstants.ID_FIELD_CANNOT_BE_EMPTY);
        }
        return entityManager.find(entityClass, id);
    }

    @Override
    public Entity get(Pk id) {
        return findByPk(id);
    }

    @Override
    public List<Entity> getAll() {
        String hql = "FROM " + entityClass.getSimpleName();
        return entityManager.createQuery(hql, entityClass).getResultList();
    }

    @Override
    public Entity create(Entity entity) {
        if (entity == null) {
            throw new ValidationException(MessageConstants.ENTITY_CANNOT_BE_NULL);
        }
        entityManager.persist(entity);
        return entity;
    }

    @Override
    public Entity update(Entity entity) {
        if (entity == null) {
            throw new ValidationException(MessageConstants.ENTITY_CANNOT_BE_NULL);
        }
        return entityManager.merge(entity);
    }

    @Override
    public void delete(Pk id) {
        Entity entity = findByPk(id);
        if (entity != null) {
            entityManager.remove(entity);
        }
    }

    @Override
    public void deleteEntity(Entity entity) {
        if (entity != null) {
            entityManager.remove(entityManager.contains(entity) ? entity : entityManager.merge(entity));
        }
    }

    @Override
    public void saveOrUpdate(Entity entity) {
        update(entity);
    }

    @Override
    public Integer getCount() {
        String hql = "SELECT COUNT(e) FROM " + entityClass.getSimpleName() + " e";
        Long count = entityManager.createQuery(hql, Long.class).getSingleResult();
        return count != null ? count.intValue() : 0;
    }
}
```

---

## 4. Cách triển khai một Entity DAO cụ thể

```java
// 1. Interface đặt tại: com.company.project.dao
public interface ICourseDao extends IPaginationSortingDao<Long, Course> {
    List<Course> findByPriceRange(Double minPrice, Double maxPrice);
}

// 2. Class Impl đặt tại: com.company.project.dao.impl
@Repository
public class CourseDaoImpl extends HibernatePaginationSortingDao<Long, Course> implements ICourseDao {

    @Autowired
    public CourseDaoImpl(EntityManager entityManager) {
        super(Course.class, entityManager);
    }

    @Override
    public List<Course> findByPriceRange(Double minPrice, Double maxPrice) {
        return entityManager.createQuery(
                "FROM Course c WHERE c.price BETWEEN :min AND :max", Course.class)
                .setParameter("min", minPrice)
                .setParameter("max", maxPrice)
                .getResultList();
    }
}
```
