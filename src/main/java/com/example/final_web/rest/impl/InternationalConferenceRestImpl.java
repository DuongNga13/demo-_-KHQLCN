package com.example.final_web.rest.impl;

import com.example.final_web.common.ApiResponse;
import com.example.final_web.common.MessageConstants;
import com.example.final_web.dto.ConferenceRegistrationRequestDTO;
import com.example.final_web.dto.InternationalConferenceRequestDTO;
import com.example.final_web.dto.InternationalConferenceResponseDTO;
import com.example.final_web.dto.PageResponse;
import com.example.final_web.rest.InternationalConferenceRest;
import com.example.final_web.service.InternationalConferenceService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class InternationalConferenceRestImpl implements InternationalConferenceRest {

    private final InternationalConferenceService conferenceService;

    public InternationalConferenceRestImpl(InternationalConferenceService conferenceService) {
        this.conferenceService = conferenceService;
    }

    @Override
    public ResponseEntity<ApiResponse<PageResponse<InternationalConferenceResponseDTO>>> getConferences(
            String keyword, String academicYear, String field, String resolutionStatus, Integer userId, int page, int size) {
        PageResponse<InternationalConferenceResponseDTO> response =
                conferenceService.getConferences(keyword, academicYear, field, resolutionStatus, userId, page, size);
        return ResponseEntity.ok(ApiResponse.ok(response));
    }

    @Override
    public ResponseEntity<ApiResponse<InternationalConferenceResponseDTO>> getConferenceById(Integer id, Integer userId) {
        InternationalConferenceResponseDTO response = conferenceService.getConferenceById(id, userId);
        return ResponseEntity.ok(ApiResponse.ok(response));
    }

    @Override
    public ResponseEntity<ApiResponse<InternationalConferenceResponseDTO>> createConference(InternationalConferenceRequestDTO request) {
        InternationalConferenceResponseDTO response = conferenceService.createConference(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok(MessageConstants.MSG_CREATED, response));
    }

    @Override
    public ResponseEntity<ApiResponse<InternationalConferenceResponseDTO>> updateConference(Integer id, InternationalConferenceRequestDTO request) {
        InternationalConferenceResponseDTO response = conferenceService.updateConference(id, request);
        return ResponseEntity.ok(ApiResponse.ok(MessageConstants.MSG_UPDATED, response));
    }

    @Override
    public ResponseEntity<ApiResponse<Void>> deleteConference(Integer id) {
        conferenceService.deleteConference(id);
        return ResponseEntity.ok(ApiResponse.ok(MessageConstants.MSG_DELETED, null));
    }

    @Override
    public ResponseEntity<ApiResponse<InternationalConferenceResponseDTO>> registerConference(
            Integer id, Integer userId, String status, ConferenceRegistrationRequestDTO request) {
        Integer effectiveUserId = (request != null && request.getUserId() != null) ? request.getUserId() : userId;
        String effectiveStatus = (request != null && request.getStatus() != null) ? request.getStatus() : status;
        InternationalConferenceResponseDTO response = conferenceService.registerConference(id, effectiveUserId, effectiveStatus);
        return ResponseEntity.ok(ApiResponse.ok("Cập nhật trạng thái đăng ký hội thảo thành công", response));
    }
}
