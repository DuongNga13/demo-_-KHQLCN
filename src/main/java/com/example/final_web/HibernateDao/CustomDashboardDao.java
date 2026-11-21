package com.example.final_web.HibernateDao;

import java.util.Map;

public interface CustomDashboardDao {
    Map<String, Long> getResearchFieldDistribution();
    Map<String, Map<String, Long>> getPublicationsBySemesterAndScope();
    long countUpcomingInternationalConferences();
}
