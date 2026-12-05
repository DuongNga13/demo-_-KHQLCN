package com.example.final_web.rest.impl;

import com.example.final_web.common.ApiResponse;
import com.example.final_web.common.MessageConstants;
import com.example.final_web.dto.GuidanceAssignmentRequestDTO;
import com.example.final_web.dto.GuidanceAssignmentResponseDTO;
import com.example.final_web.dto.PageResponse;
import com.example.final_web.rest.GuidanceAssignmentRest;
import com.example.final_web.service.GuidanceAssignmentService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
public class GuidanceAssignmentRestImpl implements GuidanceAssignmentRest {

    private final GuidanceAssignmentService guidanceService;

    public GuidanceAssignmentRestImpl(GuidanceAssignmentService guidanceService) {
        this.guidanceService = guidanceService;
    }

    @Override
    public ResponseEntity<ApiResponse<PageResponse<GuidanceAssignmentResponseDTO>>> getGuidanceAssignments(
            String guidanceType, String academicYear, String status, String keyword, int page, int size) {
        PageResponse<GuidanceAssignmentResponseDTO> response = guidanceService.getGuidanceAssignments(guidanceType, academicYear, status, keyword, page, size);
        return ResponseEntity.ok(ApiResponse.ok(response));
    }

    @Override
    public ResponseEntity<ApiResponse<GuidanceAssignmentResponseDTO>> getGuidanceById(Integer id) {
        GuidanceAssignmentResponseDTO response = guidanceService.getGuidanceById(id);
        return ResponseEntity.ok(ApiResponse.ok(response));
    }

    @Override
    public ResponseEntity<ApiResponse<GuidanceAssignmentResponseDTO>> createGuidance(GuidanceAssignmentRequestDTO request) {
        GuidanceAssignmentResponseDTO response = guidanceService.createGuidance(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok(MessageConstants.MSG_CREATED, response));
    }

    @Override
    public ResponseEntity<ApiResponse<GuidanceAssignmentResponseDTO>> updateGuidance(Integer id, GuidanceAssignmentRequestDTO request) {
        GuidanceAssignmentResponseDTO response = guidanceService.updateGuidance(id, request);
        return ResponseEntity.ok(ApiResponse.ok(MessageConstants.MSG_UPDATED, response));
    }

    @Override
    public ResponseEntity<ApiResponse<Void>> deleteGuidance(Integer id) {
        guidanceService.deleteGuidance(id);
        return ResponseEntity.ok(ApiResponse.ok(MessageConstants.MSG_DELETED, null));
    }

    @Override
    public ResponseEntity<ApiResponse<GuidanceAssignmentResponseDTO>> approveGuidance(Integer id) {
        GuidanceAssignmentResponseDTO response = guidanceService.approveGuidance(id);
        return ResponseEntity.ok(ApiResponse.ok(MessageConstants.MSG_UPDATED, response));
    }

    @Override
    public ResponseEntity<ApiResponse<GuidanceAssignmentResponseDTO>> requestSupplement(Integer id, Map<String, Object> body) {
        String note = body != null && body.get("note") != null ? String.valueOf(body.get("note")) : "";
        GuidanceAssignmentResponseDTO response = guidanceService.requestSupplement(id, note);
        return ResponseEntity.ok(ApiResponse.ok(MessageConstants.MSG_UPDATED, response));
    }
}
