package com.example.final_web.rest;

import com.example.final_web.common.APIConstants;
import com.example.final_web.common.ApiResponse;
import com.example.final_web.dto.GuidanceAssignmentRequestDTO;
import com.example.final_web.dto.GuidanceAssignmentResponseDTO;
import com.example.final_web.dto.PageResponse;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RequestMapping(APIConstants.GUIDANCE_API)
public interface GuidanceAssignmentRest {

    @GetMapping
    ResponseEntity<ApiResponse<PageResponse<GuidanceAssignmentResponseDTO>>> getGuidanceAssignments(
            @RequestParam(required = false) String guidanceType,
            @RequestParam(required = false) String academicYear,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = APIConstants.DEFAULT_PAGE_NUMBER) int page,
            @RequestParam(defaultValue = APIConstants.DEFAULT_PAGE_SIZE) int size);

    @GetMapping("/{id}")
    ResponseEntity<ApiResponse<GuidanceAssignmentResponseDTO>> getGuidanceById(@PathVariable Integer id);

    @PostMapping
    ResponseEntity<ApiResponse<GuidanceAssignmentResponseDTO>> createGuidance(
            @Valid @RequestBody GuidanceAssignmentRequestDTO request);

    @PutMapping("/{id}")
    ResponseEntity<ApiResponse<GuidanceAssignmentResponseDTO>> updateGuidance(
            @PathVariable Integer id,
            @Valid @RequestBody GuidanceAssignmentRequestDTO request);

    @DeleteMapping("/{id}")
    ResponseEntity<ApiResponse<Void>> deleteGuidance(@PathVariable Integer id);

    @PostMapping("/{id}/approve")
    ResponseEntity<ApiResponse<GuidanceAssignmentResponseDTO>> approveGuidance(@PathVariable Integer id);

    @PostMapping("/{id}/supplement")
    ResponseEntity<ApiResponse<GuidanceAssignmentResponseDTO>> requestSupplement(
            @PathVariable Integer id,
            @RequestBody(required = false) Map<String, Object> body);
}
