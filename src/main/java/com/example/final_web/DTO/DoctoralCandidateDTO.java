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
}
