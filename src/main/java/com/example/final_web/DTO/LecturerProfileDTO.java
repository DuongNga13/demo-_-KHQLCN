package com.example.final_web.dto;

import lombok.*;
import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LecturerProfileDTO {
    private Integer profileId;
    private Integer userId;
    private String fullName;
    private String email;
    private String academicTitle;
    private String position;
    private String workUnit;
    private String specialization;
    private String englishCertificate;
    private LocalDate englishCertDate;
    private String itCertificate;
    private LocalDate itCertDate;
    private Integer mainAuthorBookCount;
    private Integer coAuthorBookCount;
    private Integer phdGuidanceCount;
    private Integer bscGuidanceCount;
    private Integer leadProjectCount;
    private Integer joinProjectCount;
    private String lecturerRank;
    private String passportFullName;
    private String passportType;
    private String passportReturnPlace;
    private LocalDate passportDate;
}
