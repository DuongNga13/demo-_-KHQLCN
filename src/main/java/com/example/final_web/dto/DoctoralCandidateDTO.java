package com.example.final_web.dto;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DoctoralCandidateDTO {
    private Integer candidateId;
    private String candidateName;
    private String dissertationTitle;
    private String academicYearCohort;
    private String degreeLevel;
    private String researchStatus;
    private String department;
    private String trainingInstitution;
    private Integer primaryAdvisorId;
    private String primaryAdvisorName;
    private String advisorNames;
    private String notes;

    public Integer getCandidateId() { return candidateId; }
    public void setCandidateId(Integer candidateId) { this.candidateId = candidateId; }

    public String getCandidateName() { return candidateName; }
    public void setCandidateName(String candidateName) { this.candidateName = candidateName; }

    public String getDissertationTitle() { return dissertationTitle; }
    public void setDissertationTitle(String dissertationTitle) { this.dissertationTitle = dissertationTitle; }

    public String getAcademicYearCohort() { return academicYearCohort; }
    public void setAcademicYearCohort(String academicYearCohort) { this.academicYearCohort = academicYearCohort; }

    public String getDegreeLevel() { return degreeLevel; }
    public void setDegreeLevel(String degreeLevel) { this.degreeLevel = degreeLevel; }

    public String getResearchStatus() { return researchStatus; }
    public void setResearchStatus(String researchStatus) { this.researchStatus = researchStatus; }

    public String getDepartment() { return department; }
    public void setDepartment(String department) { this.department = department; }

    public String getTrainingInstitution() { return trainingInstitution; }
    public void setTrainingInstitution(String trainingInstitution) { this.trainingInstitution = trainingInstitution; }

    public Integer getPrimaryAdvisorId() { return primaryAdvisorId; }
    public void setPrimaryAdvisorId(Integer primaryAdvisorId) { this.primaryAdvisorId = primaryAdvisorId; }

    public String getPrimaryAdvisorName() { return primaryAdvisorName; }
    public void setPrimaryAdvisorName(String primaryAdvisorName) { this.primaryAdvisorName = primaryAdvisorName; }

    public String getAdvisorNames() { return advisorNames; }
    public void setAdvisorNames(String advisorNames) { this.advisorNames = advisorNames; }

    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }
}
