package com.example.final_web.service;

import com.example.final_web.common.PageResponse;
import com.example.final_web.dto.GuidanceAssignmentRequestDTO;
import com.example.final_web.dto.GuidanceAssignmentResponseDTO;

public interface GuidanceAssignmentService {
    PageResponse<GuidanceAssignmentResponseDTO> getGuidanceAssignments(String guidanceType, String academicYear, String status, String keyword, int page, int size);
    GuidanceAssignmentResponseDTO getGuidanceById(Integer assignmentId);
    GuidanceAssignmentResponseDTO createGuidance(GuidanceAssignmentRequestDTO request);
    GuidanceAssignmentResponseDTO updateGuidance(Integer assignmentId, GuidanceAssignmentRequestDTO request);
    void deleteGuidance(Integer assignmentId);
}
