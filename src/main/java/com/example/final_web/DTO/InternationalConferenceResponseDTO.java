package com.example.final_web.dto;

import lombok.*;
import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class InternationalConferenceResponseDTO {
    private Integer conferenceId;
    private String conferenceName;
    private LocalDate submissionDeadline;
    private LocalDate startDate;
    private LocalDate endDate;
    private String location;
    private String field;
    private String resolutionStatus;
    private String academicYear;
    private String notes;
    private String registrationStatus; // Đăng ký, Đã đăng ký, Từ chối
}
