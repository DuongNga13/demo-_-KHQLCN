package com.company.project.dao.hibernateDao;

import com.company.project.dao.IPaginationSortingDao;
import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Root;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;

import java.io.Serializable;
import java.util.Collections;
import java.util.List;
import java.util.regex.Pattern;

/**
 * Implementation of IPaginationSortingDao.
 * Provides safe pagination, dynamic sorting, and SQL injection prevention.
 *
 * @param <Pk>     Primary Key type
 * @param <Entity> JPA Entity class type
 */
public abstract class HibernatePaginationSortingDao<Pk extends Serializable, Entity>
        extends HibernateGenericDao<Pk, Entity>
        implements IPaginationSortingDao<Pk, Entity> {

    private static final Pattern IDENTIFIER_PATTERN = Pattern.compile("^[a-zA-Z0-9_]+$");

    public HibernatePaginationSortingDao(Class<Entity> entityClass, EntityManager entityManager) {
        super(entityClass, entityManager);
    }

    protected boolean isValidIdentifier(String name) {
        return name != null && IDENTIFIER_PATTERN.matcher(name).matches();
    }

    protected Sort buildSort(String sortBy, String direction) {
        if (!isValidIdentifier(sortBy)) {
            sortBy = "id";
        }
        Sort.Direction dir = "desc".equalsIgnoreCase(direction) ? Sort.Direction.DESC : Sort.Direction.ASC;
        return Sort.by(dir, sortBy);
    }

    @Override
    public Page<Entity> findAllPaged(int page, int size, String sortBy, String direction) {
        Sort sort = buildSort(sortBy, direction);
        PageRequest pageRequest = PageRequest.of(page, size, sort);

        String sortCol = sort.iterator().next().getProperty();
        String sortDir = sort.iterator().next().getDirection().name();

        String countHql = "SELECT COUNT(e) FROM " + entityClass.getSimpleName() + " e";
        Long total = entityManager.createQuery(countHql, Long.class).getSingleResult();

        if (total == null || total == 0) {
            return new PageImpl<>(Collections.emptyList(), pageRequest, 0);
        }

        String dataHql = "FROM " + entityClass.getSimpleName() + " e ORDER BY e." + sortCol + " " + sortDir;
        List<Entity> list = entityManager.createQuery(dataHql, entityClass)
                .setFirstResult((int) pageRequest.getOffset())
                .setMaxResults(pageRequest.getPageSize())
                .getResultList();

        return new PageImpl<>(list, pageRequest, total);
    }

    @Override
    public List<Entity> findAllSorted(String sortBy, String direction) {
        Sort sort = buildSort(sortBy, direction);
        String sortCol = sort.iterator().next().getProperty();
        String sortDir = sort.iterator().next().getDirection().name();
        String hql = "FROM " + entityClass.getSimpleName() + " e ORDER BY e." + sortCol + " " + sortDir;
        return entityManager.createQuery(hql, entityClass).getResultList();
    }

    @Override
    public Entity findByField(String fieldName, Object value) {
        if (!isValidIdentifier(fieldName)) {
            throw new IllegalArgumentException("Invalid field name: " + fieldName);
        }
        String hql = "FROM " + entityClass.getSimpleName() + " e WHERE e." + fieldName + " = :val";
        List<Entity> list = entityManager.createQuery(hql, entityClass)
                .setParameter("val", value)
                .setMaxResults(1)
                .getResultList();
        return list.isEmpty() ? null : list.get(0);
    }

    @Override
    public List<Entity> findByFieldList(String fieldName, Object value) {
        if (!isValidIdentifier(fieldName)) {
            throw new IllegalArgumentException("Invalid field name: " + fieldName);
        }
        String hql = "FROM " + entityClass.getSimpleName() + " e WHERE e." + fieldName + " = :val";
        return entityManager.createQuery(hql, entityClass)
                .setParameter("val", value)
                .getResultList();
    }

    @Override
    public Page<Entity> findByFieldPaged(String fieldName, Object value, int page, int size, String sortBy, String direction) {
        if (!isValidIdentifier(fieldName)) {
            throw new IllegalArgumentException("Invalid field name: " + fieldName);
        }
        Sort sort = buildSort(sortBy, direction);
        PageRequest pageRequest = PageRequest.of(page, size, sort);
        String sortCol = sort.iterator().next().getProperty();
        String sortDir = sort.iterator().next().getDirection().name();

        String countHql = "SELECT COUNT(e) FROM " + entityClass.getSimpleName() + " e WHERE e." + fieldName + " = :val";
        Long total = entityManager.createQuery(countHql, Long.class)
                .setParameter("val", value)
                .getSingleResult();

        if (total == null || total == 0) {
            return new PageImpl<>(Collections.emptyList(), pageRequest, 0);
        }

        String dataHql = "FROM " + entityClass.getSimpleName() + " e WHERE e." + fieldName + " = :val ORDER BY e." + sortCol + " " + sortDir;
        List<Entity> list = entityManager.createQuery(dataHql, entityClass)
                .setParameter("val", value)
                .setFirstResult((int) pageRequest.getOffset())
                .setMaxResults(pageRequest.getPageSize())
                .getResultList();

        return new PageImpl<>(list, pageRequest, total);
    }

    @Override
    public List<Entity> search(String query, Integer lowerLimit, Integer upperLimit, String orderBy, String orderType) {
        logger.info("Generic search: query={}, lowerLimit={}, upperLimit={}, orderBy={}, orderType={}",
                query, lowerLimit, upperLimit, orderBy, orderType);

        CriteriaBuilder cb = entityManager.getCriteriaBuilder();
        CriteriaQuery<Entity> cq = cb.createQuery(entityClass);
        Root<Entity> root = cq.from(entityClass);

        int offset = (lowerLimit != null && lowerLimit >= 0) ? lowerLimit : 0;
        int limit = (upperLimit != null && upperLimit > 0) ? upperLimit : 20;

        String sortColumn = (orderBy != null && !orderBy.isBlank()) ? orderBy : "id";
        String sortDir = (orderType != null && !orderType.isBlank()) ? orderType : "asc";

        if (isValidIdentifier(sortColumn)) {
            if ("desc".equalsIgnoreCase(sortDir)) {
                cq.orderBy(cb.desc(root.get(sortColumn)));
            } else {
                cq.orderBy(cb.asc(root.get(sortColumn)));
            }
        }

        TypedQuery<Entity> typedQuery = entityManager.createQuery(cq);
        typedQuery.setFirstResult(offset);
        typedQuery.setMaxResults(limit);

        return typedQuery.getResultList();
    }
}
