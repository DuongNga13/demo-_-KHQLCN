package com.example.final_web.dao.impl;

import com.example.final_web.dao.CustomDashboardDao;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.hibernate.Session;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Repository
public class CustomDashboardDaoImpl implements CustomDashboardDao {

    @PersistenceContext
    private EntityManager entityManager;

    private Session getSession() {
        return entityManager.unwrap(Session.class);
    }

    @Override
    public Map<String, Long> getResearchFieldDistribution() {
        String hql = "SELECT p.researchField, COUNT(p) FROM ResearchProject p " +
                     "WHERE (p.isDeleted = false OR p.isDeleted IS NULL) " +
                     "GROUP BY p.researchField ORDER BY COUNT(p) DESC";
        List<Object[]> results = getSession().createQuery(hql, Object[].class).getResultList();

        Map<String, Long> distribution = new LinkedHashMap<>();
        for (Object[] row : results) {
            String field = (String) row[0];
            Long count = (Long) row[1];
            if (field != null) {
                distribution.put(field, count);
            }
        }
        return distribution;
    }

    @Override
    public Map<String, Map<String, Long>> getPublicationsBySemesterAndScope() {
        String hql = "SELECT p.semesterYear, p.journalConferenceType, COUNT(p) " +
                     "FROM ScientificPublication p " +
                     "WHERE p.semesterYear IS NOT NULL AND (p.isDeleted = false OR p.isDeleted IS NULL) " +
                     "GROUP BY p.semesterYear, p.journalConferenceType " +
                     "ORDER BY p.semesterYear ASC";
        List<Object[]> results = getSession().createQuery(hql, Object[].class).getResultList();

        Map<String, Map<String, Long>> semesterMap = new LinkedHashMap<>();
        for (Object[] row : results) {
            String semester = (String) row[0];
            String type = (String) row[1];
            Long count = (Long) row[2];

            semesterMap.computeIfAbsent(semester, k -> new LinkedHashMap<>());
            String scope = (type != null && type.contains("quá»‘c táº¿")) ? "Quá»‘c táº¿" : "Trong nÆ°á»›c";
            semesterMap.get(semester).merge(scope, count, Long::sum);
        }
        return semesterMap;
    }

    @Override
    public long countUpcomingInternationalConferences() {
        String hql = "SELECT COUNT(c) FROM InternationalConference c " +
                     "WHERE c.startDate >= :today AND (c.isDeleted = false OR c.isDeleted IS NULL)";
        Long count = getSession().createQuery(hql, Long.class)
                .setParameter("today", LocalDate.now())
                .uniqueResult();
        return count != null ? count : 0L;
    }
}
