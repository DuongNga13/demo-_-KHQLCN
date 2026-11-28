package com.example.final_web.dto;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProjectFilterDTO {
    private String keyword;
    private String researchField;
    private String projectType;
    private String status;
    private String unit;
    private Integer year;
    @Builder.Default
    private int page = 0;
    @Builder.Default
    private int size = 10;
    @Builder.Default
    private String sortBy = "projectId";
    @Builder.Default
    private String sortDirection = "desc";
}
