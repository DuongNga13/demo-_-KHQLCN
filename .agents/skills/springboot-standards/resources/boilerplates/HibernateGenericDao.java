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

/**
 * Abstract Base Implementation for Generic Hibernate DAO.
 * Handles entity persistence, session unwrapping, and dynamic Hibernate Filters.
 *
 * @param <Pk>     Primary Key type
 * @param <Entity> JPA Entity class type
 */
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
