package com.example.final_web.dao;

import java.util.Map;

public interface CustomDashboardDao {
    Map<String, Long> getResearchFieldDistribution();
    Map<String, Map<String, Long>> getPublicationsBySemesterAndScope();
    long countUpcomingInternationalConferences();
}
