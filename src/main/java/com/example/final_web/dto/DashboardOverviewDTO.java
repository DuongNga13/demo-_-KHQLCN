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

    public long getTotalResearchProjects() { return totalResearchProjects; }
    public void setTotalResearchProjects(long totalResearchProjects) { this.totalResearchProjects = totalResearchProjects; }

    public long getTotalScientificPublications() { return totalScientificPublications; }
    public void setTotalScientificPublications(long totalScientificPublications) { this.totalScientificPublications = totalScientificPublications; }

    public long getTotalInternationalPublications() { return totalInternationalPublications; }
    public void setTotalInternationalPublications(long totalInternationalPublications) { this.totalInternationalPublications = totalInternationalPublications; }

    public long getTotalGuidanceActivities() { return totalGuidanceActivities; }
    public void setTotalGuidanceActivities(long totalGuidanceActivities) { this.totalGuidanceActivities = totalGuidanceActivities; }

    public long getTotalInternationalConferences() { return totalInternationalConferences; }
    public void setTotalInternationalConferences(long totalInternationalConferences) { this.totalInternationalConferences = totalInternationalConferences; }

    public long getUpcomingConferencesCount() { return upcomingConferencesCount; }
    public void setUpcomingConferencesCount(long upcomingConferencesCount) { this.upcomingConferencesCount = upcomingConferencesCount; }

    public Map<String, Long> getFieldDistribution() { return fieldDistribution; }
    public void setFieldDistribution(Map<String, Long> fieldDistribution) { this.fieldDistribution = fieldDistribution; }

    public Map<String, Map<String, Long>> getSemesterPublications() { return semesterPublications; }
    public void setSemesterPublications(Map<String, Map<String, Long>> semesterPublications) { this.semesterPublications = semesterPublications; }

    public List<UpcomingTaskResponseDTO> getUpcomingTasks() { return upcomingTasks; }
    public void setUpcomingTasks(List<UpcomingTaskResponseDTO> upcomingTasks) { this.upcomingTasks = upcomingTasks; }
}
