package com.example.final_web.dto;

import lombok.*;
import java.util.List;
import java.util.Map;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DashboardOverviewDTO {
    // KPI Cards:
    private long totalResearchProjects;          // e.g. 46
    private long totalScientificPublications;     // e.g. 128
    private long totalInternationalPublications;  // e.g. 86
    private long totalGuidanceActivities;         // e.g. 94 (NCS + Cao học + Đại học)
    private long totalInternationalConferences;   // e.g. 12
    private long upcomingConferencesCount;        // e.g. 4

    // Distribution Charts:
    private Map<String, Long> fieldDistribution;  // e.g. "Kỹ thuật và công nghệ": 18, "Khoa học môi trường": 12, ...
    private Map<String, Map<String, Long>> semesterPublications; // "Học kỳ 1 · 23-24": {"Quốc tế": 40, "Trong nước": 18}

    // Table: Upcoming tasks
    private List<UpcomingTaskResponseDTO> upcomingTasks;
}
