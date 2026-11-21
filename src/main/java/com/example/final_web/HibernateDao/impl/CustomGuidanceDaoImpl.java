package com.example.final_web.HibernateDao.impl;

import com.example.final_web.Entity.GuidanceAssignment;
import com.example.final_web.HibernateDao.CustomGuidanceDao;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.TypedQuery;
import jakarta.persistence.criteria.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;

@Repository
public class CustomGuidanceDaoImpl implements CustomGuidanceDao {

    @PersistenceContext
    private EntityManager entityManager;

    @Override
    public Page<GuidanceAssignment> searchThesisGuidance(String guidanceType, String academicYear, String status, String keyword, Pageable pageable) {
        CriteriaBuilder cb = entityManager.getCriteriaBuilder();

        CriteriaQuery<GuidanceAssignment> cq = cb.createQuery(GuidanceAssignment.class);
        Root<GuidanceAssignment> root = cq.from(GuidanceAssignment.class);
        List<Predicate> predicates = new ArrayList<>();

        predicates.add(cb.or(cb.isFalse(root.get("isDeleted")), cb.isNull(root.get("isDeleted"))));

        if (guidanceType != null && !guidanceType.trim().isEmpty()) {
            predicates.add(cb.equal(root.get("guidanceType"), guidanceType.trim()));
        }

        if (academicYear != null && !academicYear.trim().isEmpty()) {
            predicates.add(cb.equal(root.get("academicYear"), academicYear.trim()));
        }

        if (status != null && !status.trim().isEmpty()) {
            predicates.add(cb.equal(root.get("status"), status.trim()));
        }

        if (keyword != null && !keyword.trim().isEmpty()) {
            String pattern = "%" + keyword.trim().toLowerCase() + "%";
            Predicate topicPred = cb.like(cb.lower(root.get("topicTitle")), pattern);
            Predicate advisorPred = cb.like(cb.lower(root.get("advisor").get("fullName")), pattern);
            Predicate studentPred = cb.like(cb.lower(root.get("student").get("studentCode")), pattern);
            predicates.add(cb.or(topicPred, advisorPred, studentPred));
        }

        cq.where(predicates.toArray(new Predicate[0]));

        TypedQuery<GuidanceAssignment> query = entityManager.createQuery(cq);
        query.setFirstResult((int) pageable.getOffset());
        query.setMaxResults(pageable.getPageSize());

        List<GuidanceAssignment> results = query.getResultList();

        CriteriaQuery<Long> countCq = cb.createQuery(Long.class);
        Root<GuidanceAssignment> countRoot = countCq.from(GuidanceAssignment.class);
        List<Predicate> countPredicates = new ArrayList<>();

        countPredicates.add(cb.or(cb.isFalse(countRoot.get("isDeleted")), cb.isNull(countRoot.get("isDeleted"))));

        if (guidanceType != null && !guidanceType.trim().isEmpty()) {
            countPredicates.add(cb.equal(countRoot.get("guidanceType"), guidanceType.trim()));
        }
        if (academicYear != null && !academicYear.trim().isEmpty()) {
            countPredicates.add(cb.equal(countRoot.get("academicYear"), academicYear.trim()));
        }
        if (status != null && !status.trim().isEmpty()) {
            countPredicates.add(cb.equal(countRoot.get("status"), status.trim()));
        }
        if (keyword != null && !keyword.trim().isEmpty()) {
            String pattern = "%" + keyword.trim().toLowerCase() + "%";
            Predicate topicPred = cb.like(cb.lower(countRoot.get("topicTitle")), pattern);
            Predicate advisorPred = cb.like(cb.lower(countRoot.get("advisor").get("fullName")), pattern);
            Predicate studentPred = cb.like(cb.lower(countRoot.get("student").get("studentCode")), pattern);
            countPredicates.add(cb.or(topicPred, advisorPred, studentPred));
        }

        countCq.select(cb.count(countRoot)).where(countPredicates.toArray(new Predicate[0]));
        Long total = entityManager.createQuery(countCq).getSingleResult();

        return new PageImpl<>(results, pageable, total);
    }
}
