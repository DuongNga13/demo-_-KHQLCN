package com.example.final_web.dto;

import lombok.*;
import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PedagogicalCertificateDTO {
    private Integer certId;
    private Integer userId;
    private String lecturerName;
    private LocalDate birthDate;
    private String homeTown;
    private String gender;
    private String qualification;
    private String major;
    private Integer careerStartYear;
    private String pedagogicalCertStatus;
    private LocalDate pedagogicalCertDate;
    private String eduManagementCertStatus;
    private LocalDate eduManagementCertDate;
    private String basicItCertStatus;
    private LocalDate basicItCertDate;
    private String advancedItCertStatus;
    private LocalDate advancedItCertDate;
}
