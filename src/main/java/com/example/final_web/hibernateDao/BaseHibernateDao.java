package com.example.final_web.hibernateDao;

import com.example.final_web.dao.BaseDao;
import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;
import org.hibernate.Session;
import org.springframework.data.jpa.repository.support.SimpleJpaRepository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Base class generic dùng chung cho các thao tác CRUD và truy vấn JPQL/HQL,
 * kế thừa SimpleJpaRepository của Spring Data JPA.
 * Không gắn @Repository (không phải bean trực tiếp).
 *
 * @param <Pk>     Kiểu khóa chính của Entity
 * @param <Entity> Kiểu Entity được quản lý
 */
public abstract class BaseHibernateDao<Pk, Entity>
        extends SimpleJpaRepository<Entity, Pk>
        implements BaseDao<Entity, Pk> {

    protected final Class<Entity> entityClass;
    protected final EntityManager entityManager;

    protected BaseHibernateDao(Class<Entity> entityClass, EntityManager entityManager) {
        super(entityClass, entityManager);
        this.entityClass = entityClass;
        this.entityManager = entityManager;
    }

    protected EntityManager getEntityManager() {
        return entityManager;
    }

    protected Session getSession() {
        return entityManager.unwrap(Session.class);
    }

    // ==================== CRUD Operations ====================

    @Override
    @Transactional
    public <S extends Entity> S save(S entity) {
        return super.save(entity);
    }

    @Override
    @Transactional
    public <S extends Entity> List<S> saveAll(Iterable<S> entities) {
        return super.saveAll(entities);
    }

    @Override
    @Transactional
    public <S extends Entity> S saveAndFlush(S entity) {
        return super.saveAndFlush(entity);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Entity> findById(Pk id) {
        if (id == null) {
            return Optional.empty();
        }
        return super.findById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Entity> findAll() {
        return super.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public List<Entity> findAllById(Iterable<Pk> ids) {
        return super.findAllById(ids);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean existsById(Pk id) {
        return id != null && super.existsById(id);
    }

    @Override
    @Transactional
    public void deleteById(Pk id) {
        if (id != null) {
            super.deleteById(id);
        }
    }

    @Override
    @Transactional
    public void delete(Entity entity) {
        if (entity != null) {
            super.delete(entity);
        }
    }

    @Override
    @Transactional
    public void deleteAllById(Iterable<? extends Pk> ids) {
        super.deleteAllById(ids);
    }

    @Override
    @Transactional
    public void deleteAll(Iterable<? extends Entity> entities) {
        super.deleteAll(entities);
    }

    @Override
    @Transactional(readOnly = true)
    public long count() {
        return super.count();
    }

    // ==================== JPQL / HQL Helpers ====================

    protected List<Entity> findByJpql(String jpql, Map<String, Object> params) {
        TypedQuery<Entity> query = entityManager.createQuery(jpql, entityClass);
        if (params != null) {
            params.forEach(query::setParameter);
        }
        return query.getResultList();
    }

    protected Optional<Entity> findSingleByJpql(String jpql, Map<String, Object> params) {
        List<Entity> results = findByJpql(jpql, params);
        return results.isEmpty() ? Optional.empty() : Optional.of(results.get(0));
    }

    protected long countByJpql(String jpql, Map<String, Object> params) {
        TypedQuery<Long> query = entityManager.createQuery(jpql, Long.class);
        if (params != null) {
            params.forEach(query::setParameter);
        }
        Long total = query.getSingleResult();
        return total != null ? total : 0L;
    }

    protected int executeUpdateJpql(String jpql, Map<String, Object> params) {
        var query = entityManager.createQuery(jpql);
        if (params != null) {
            params.forEach(query::setParameter);
        }
        return query.executeUpdate();
    }
}
