package com.example.final_web.hibernateDao;

import com.example.final_web.dao.CustomProjectDao;
import com.example.final_web.dto.ProjectFilterDTO;
import com.example.final_web.entity.ResearchProject;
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
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Repository
public class CustomProjectDaoImpl implements CustomProjectDao {

    @PersistenceContext
    private EntityManager entityManager;

    private Session getSession() {
        return entityManager.unwrap(Session.class);
    }

    @Override
    public Page<ResearchProject> findProjectsByDynamicCriteria(ProjectFilterDTO filter) {
        Session session = getSession();
        CriteriaBuilder cb = session.getCriteriaBuilder();

        CriteriaQuery<ResearchProject> cq = cb.createQuery(ResearchProject.class);
        Root<ResearchProject> root = cq.from(ResearchProject.class);
        List<Predicate> predicates = buildPredicates(filter, cb, root);
        cq.where(predicates.toArray(new Predicate[0]));

        String sortBy = (filter.getSortBy() != null && !filter.getSortBy().isEmpty()) ? filter.getSortBy() : "projectId";
        if ("asc".equalsIgnoreCase(filter.getSortDirection())) {
            cq.orderBy(cb.asc(root.get(sortBy)));
        } else {
            cq.orderBy(cb.desc(root.get(sortBy)));
        }

        Query<ResearchProject> query = session.createQuery(cq);
        int pageNo = Math.max(filter.getPage(), 0);
        int pageSize = filter.getSize() > 0 ? filter.getSize() : 10;
        query.setFirstResult(pageNo * pageSize);
        query.setMaxResults(pageSize);

        List<ResearchProject> results = query.getResultList();

        CriteriaQuery<Long> countCq = cb.createQuery(Long.class);
        Root<ResearchProject> countRoot = countCq.from(ResearchProject.class);
        List<Predicate> countPredicates = buildPredicates(filter, cb, countRoot);
        countCq.select(cb.count(countRoot)).where(countPredicates.toArray(new Predicate[0]));

        Long total = session.createQuery(countCq).uniqueResult();

        return new PageImpl<>(results, PageRequest.of(pageNo, pageSize), total != null ? total : 0L);
    }

    private List<Predicate> buildPredicates(ProjectFilterDTO filter, CriteriaBuilder cb, Root<ResearchProject> root) {
        List<Predicate> predicates = new ArrayList<>();
        predicates.add(cb.or(cb.isFalse(root.get("isDeleted")), cb.isNull(root.get("isDeleted"))));

        if (filter.getKeyword() != null && !filter.getKeyword().trim().isEmpty()) {
            String pattern = "%" + filter.getKeyword().trim().toLowerCase() + "%";
            Predicate titlePred = cb.like(cb.lower(root.get("projectTitle")), pattern);
            Predicate codePred = cb.like(cb.lower(root.get("projectCode")), pattern);
            Predicate memberPred = cb.like(cb.lower(root.get("memberList")), pattern);
            predicates.add(cb.or(titlePred, codePred, memberPred));
        }

        if (filter.getResearchField() != null && !filter.getResearchField().trim().isEmpty()) {
            predicates.add(cb.equal(root.get("researchField"), filter.getResearchField().trim()));
        }
        if (filter.getProjectType() != null && !filter.getProjectType().trim().isEmpty()) {
            predicates.add(cb.equal(root.get("projectType"), filter.getProjectType().trim()));
        }
        if (filter.getStatus() != null && !filter.getStatus().trim().isEmpty()) {
            predicates.add(cb.equal(root.get("status"), filter.getStatus().trim()));
        }
        if (filter.getUnit() != null && !filter.getUnit().trim().isEmpty()) {
            predicates.add(cb.equal(root.get("hostingUnit"), filter.getUnit().trim()));
        }
        if (filter.getYear() != null && filter.getYear() > 0) {
            LocalDate startOfYear = LocalDate.of(filter.getYear(), 1, 1);
            LocalDate endOfYear = LocalDate.of(filter.getYear(), 12, 31);
            predicates.add(cb.between(root.get("startDate"), startOfYear, endOfYear));
        }

        return predicates;
    }
}
