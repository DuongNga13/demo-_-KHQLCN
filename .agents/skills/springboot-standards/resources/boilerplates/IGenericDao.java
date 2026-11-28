package com.company.project.dao;

import org.hibernate.Session;
import java.io.Serializable;
import java.util.List;
import java.util.Map;

/**
 * Root Generic DAO Interface.
 * Defines standard CRUD operations, primary key lookups, and Hibernate Session / Filter capabilities.
 *
 * @param <Pk>     Primary Key type (e.g. Long, String, UUID)
 * @param <Entity> JPA Entity class type
 */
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

    // ──────────── Hibernate Session & Filter Management ────────────

    Session getSession();

    void enableFilter(String filterName, String paramName, Object value);

    void enableFilter(String filterName, Map<String, Object> params);

    void disableFilter(String filterName);
}
