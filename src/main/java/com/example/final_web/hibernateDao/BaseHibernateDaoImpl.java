package com.example.final_web.hibernateDao;

import com.example.final_web.dao.BaseDao;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.hibernate.Session;

import java.util.List;
import java.util.Optional;

public abstract class BaseHibernateDaoImpl<T, ID> implements BaseDao<T, ID> {

    private final Class<T> entityClass;

    @PersistenceContext
    protected EntityManager entityManager;

    protected BaseHibernateDaoImpl(Class<T> entityClass) {
        this.entityClass = entityClass;
    }

    protected Session getSession() {
        return entityManager.unwrap(Session.class);
    }

    @Override
    public T save(T entity) {
        return getSession().merge(entity);
    }

    @Override
    public Optional<T> findById(ID id) {
        if (id == null) {
            return Optional.empty();
        }
        return Optional.ofNullable(getSession().get(entityClass, id));
    }

    @Override
    public List<T> findAll() {
        String hql = "FROM " + entityClass.getSimpleName();
        return getSession().createQuery(hql, entityClass).getResultList();
    }

    @Override
    public boolean existsById(ID id) {
        return findById(id).isPresent();
    }

    @Override
    public void deleteById(ID id) {
        findById(id).ifPresent(this::delete);
    }

    @Override
    public void delete(T entity) {
        if (entity == null) {
            return;
        }
        Session session = getSession();
        session.remove(session.contains(entity) ? entity : session.merge(entity));
    }

    @Override
    public long count() {
        String hql = "SELECT COUNT(e) FROM " + entityClass.getSimpleName() + " e";
        Long total = getSession().createQuery(hql, Long.class).uniqueResult();
        return total != null ? total : 0L;
    }
}
