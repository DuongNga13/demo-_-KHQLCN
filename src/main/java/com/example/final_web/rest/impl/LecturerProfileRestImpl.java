package com.example.final_web.rest.impl;

import com.example.final_web.common.ApiResponse;
import com.example.final_web.common.MessageConstants;
import com.example.final_web.dto.LecturerProfileDTO;
import com.example.final_web.dto.PageResponse;
import com.example.final_web.rest.LecturerProfileRest;
import com.example.final_web.service.LecturerProfileService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class LecturerProfileRestImpl implements LecturerProfileRest {

    private final LecturerProfileService profileService;

    public LecturerProfileRestImpl(LecturerProfileService profileService) {
        this.profileService = profileService;
    }

    @Override
    public ResponseEntity<ApiResponse<PageResponse<LecturerProfileDTO>>> getProfiles(
            String keyword, String title, int page, int size) {
        PageResponse<LecturerProfileDTO> response = profileService.getProfiles(keyword, title, page, size);
        return ResponseEntity.ok(ApiResponse.ok(response));
    }

    @Override
    public ResponseEntity<ApiResponse<LecturerProfileDTO>> getProfileByUserId(Integer userId) {
        LecturerProfileDTO response = profileService.getProfileByUserId(userId);
        return ResponseEntity.ok(ApiResponse.ok(response));
    }

    @Override
    public ResponseEntity<ApiResponse<LecturerProfileDTO>> saveProfile(LecturerProfileDTO request) {
        LecturerProfileDTO response = profileService.saveProfile(request);
        return ResponseEntity.ok(ApiResponse.ok(MessageConstants.MSG_UPDATED, response));
    }
}
