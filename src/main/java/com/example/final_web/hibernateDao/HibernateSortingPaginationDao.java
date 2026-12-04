package com.example.final_web.hibernateDao;

import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Base class generic bổ sung các phương thức Sorting & Pagination dùng chung cho tầng DAO,
 * kế thừa BaseHibernateDao để có sẵn các thao tác CRUD.
 * Không gắn @Repository (không phải bean trực tiếp).
 *
 * @param <Pk>     Kiểu khóa chính của Entity
 * @param <Entity> Kiểu Entity được quản lý
 */
public abstract class HibernateSortingPaginationDao<Pk, Entity> extends BaseHibernateDao<Pk, Entity> {

    protected HibernateSortingPaginationDao(Class<Entity> entityClass, EntityManager entityManager) {
        super(entityClass, entityManager);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Entity> findAll(Sort sort) {
        return super.findAll(sort);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<Entity> findAll(Pageable pageable) {
        return super.findAll(pageable);
    }

    @Transactional(readOnly = true)
    public List<Entity> findAllSorted(String sortBy, String direction) {
        Sort sort = buildSort(sortBy, direction);
        return findAll(sort);
    }

    @Transactional(readOnly = true)
    public Page<Entity> findAllPaged(int page, int size, String sortBy, String direction) {
        Pageable pageable = PageRequest.of(Math.max(page, 0), Math.max(size, 1), buildSort(sortBy, direction));
        return findAll(pageable);
    }

    protected List<Entity> findSortedByJpql(String jpql, Map<String, Object> params, Sort sort) {
        String finalJpql = appendOrderBy(jpql, sort);
        return findByJpql(finalJpql, params);
    }

    protected Page<Entity> findPageByJpql(String jpql, String countJpql, Map<String, Object> params, Pageable pageable) {
        String finalJpql = appendOrderBy(jpql, pageable.getSort());
        TypedQuery<Entity> query = entityManager.createQuery(finalJpql, entityClass);
        if (params != null) {
            params.forEach(query::setParameter);
        }
        if (pageable.isPaged()) {
            query.setFirstResult((int) pageable.getOffset());
            query.setMaxResults(pageable.getPageSize());
        }
        List<Entity> content = query.getResultList();
        long total = countByJpql(countJpql, params);
        return new PageImpl<>(content, pageable, total);
    }

    protected Sort buildSort(String sortBy, String direction) {
        if (sortBy == null || sortBy.isBlank()) {
            return Sort.unsorted();
        }
        Sort.Direction dir = "desc".equalsIgnoreCase(direction) ? Sort.Direction.DESC : Sort.Direction.ASC;
        return Sort.by(dir, sortBy.trim());
    }

    protected String appendOrderBy(String jpql, Sort sort) {
        if (sort == null || sort.isUnsorted() || jpql.toLowerCase().contains("order by")) {
            return jpql;
        }
        String orderClause = sort.stream()
                .map(order -> order.getProperty() + " " + order.getDirection().name())
                .collect(Collectors.joining(", "));
        return jpql + " ORDER BY " + orderClause;
    }
}
