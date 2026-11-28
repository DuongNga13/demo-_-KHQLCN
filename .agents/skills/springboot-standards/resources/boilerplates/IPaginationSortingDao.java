package com.company.project.dao;

import org.springframework.data.domain.Page;
import java.io.Serializable;
import java.util.List;

/**
 * Generic Pagination and Sorting DAO Interface.
 * Extends IGenericDao with paging, dynamic column sorting, and FIQL search.
 *
 * @param <Pk>     Primary Key type
 * @param <Entity> JPA Entity class type
 */
public interface IPaginationSortingDao<Pk extends Serializable, Entity> extends IGenericDao<Pk, Entity> {

    Page<Entity> findAllPaged(int page, int size, String sortBy, String direction);

    List<Entity> findAllSorted(String sortBy, String direction);

    Entity findByField(String fieldName, Object value);

    List<Entity> findByFieldList(String fieldName, Object value);

    Page<Entity> findByFieldPaged(String fieldName, Object value, int page, int size, String sortBy, String direction);

    // ──────────── Dynamic FIQL / Criteria Search with Limits ────────────

    List<Entity> search(String query, Integer lowerLimit, Integer upperLimit, String orderBy, String orderType);
}
