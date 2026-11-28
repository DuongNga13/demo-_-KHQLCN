package com.example.final_web.hibernateDao;

import com.example.final_web.dao.CustomGuidanceDao;
import com.example.final_web.entity.GuidanceAssignment;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import org.hibernate.Session;
import org.hibernate.query.Query;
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

    private Session getSession() {
        return entityManager.unwrap(Session.class);
    }

    @Override
    public Page<GuidanceAssignment> searchThesisGuidance(String guidanceType, String academicYear, String status, String keyword, Pageable pageable) {
        Session session = getSession();
        CriteriaBuilder cb = session.getCriteriaBuilder();

        CriteriaQuery<GuidanceAssignment> cq = cb.createQuery(GuidanceAssignment.class);
        Root<GuidanceAssignment> root = cq.from(GuidanceAssignment.class);
        List<Predicate> predicates = buildPredicates(guidanceType, academicYear, status, keyword, cb, root);
        cq.where(predicates.toArray(new Predicate[0]));

        Query<GuidanceAssignment> query = session.createQuery(cq);
        query.setFirstResult((int) pageable.getOffset());
        query.setMaxResults(pageable.getPageSize());
        List<GuidanceAssignment> results = query.getResultList();

        CriteriaQuery<Long> countCq = cb.createQuery(Long.class);
        Root<GuidanceAssignment> countRoot = countCq.from(GuidanceAssignment.class);
        List<Predicate> countPredicates = buildPredicates(guidanceType, academicYear, status, keyword, cb, countRoot);
        countCq.select(cb.count(countRoot)).where(countPredicates.toArray(new Predicate[0]));
        Long total = session.createQuery(countCq).uniqueResult();

        return new PageImpl<>(results, pageable, total != null ? total : 0L);
    }

    private List<Predicate> buildPredicates(String guidanceType, String academicYear, String status, String keyword,
                                            CriteriaBuilder cb, Root<GuidanceAssignment> root) {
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
        return predicates;
    }
}
