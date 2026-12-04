package com.example.final_web.dto;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ConferenceRegistrationRequestDTO {
    private Integer userId;
    private String status; // Đăng ký, Đã đăng ký, Từ chối
}
