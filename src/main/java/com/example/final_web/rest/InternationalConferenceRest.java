package com.example.final_web.rest;

import com.example.final_web.common.APIConstants;
import com.example.final_web.common.ApiResponse;
import com.example.final_web.dto.ConferenceRegistrationRequestDTO;
import com.example.final_web.dto.InternationalConferenceRequestDTO;
import com.example.final_web.dto.InternationalConferenceResponseDTO;
import com.example.final_web.dto.PageResponse;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RequestMapping(APIConstants.CONFERENCES_API)
public interface InternationalConferenceRest {

    @GetMapping
    ResponseEntity<ApiResponse<PageResponse<InternationalConferenceResponseDTO>>> getConferences(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String academicYear,
            @RequestParam(required = false) String field,
            @RequestParam(required = false) String resolutionStatus,
            @RequestParam(required = false) Integer userId,
            @RequestParam(defaultValue = APIConstants.DEFAULT_PAGE_NUMBER) int page,
            @RequestParam(defaultValue = APIConstants.DEFAULT_PAGE_SIZE) int size);

    @GetMapping("/{id}")
    ResponseEntity<ApiResponse<InternationalConferenceResponseDTO>> getConferenceById(
            @PathVariable Integer id,
            @RequestParam(required = false) Integer userId);

    @PostMapping
    ResponseEntity<ApiResponse<InternationalConferenceResponseDTO>> createConference(
            @Valid @RequestBody InternationalConferenceRequestDTO request);

    @PutMapping("/{id}")
    ResponseEntity<ApiResponse<InternationalConferenceResponseDTO>> updateConference(
            @PathVariable Integer id,
            @Valid @RequestBody InternationalConferenceRequestDTO request);

    @DeleteMapping("/{id}")
    ResponseEntity<ApiResponse<Void>> deleteConference(@PathVariable Integer id);

    @PostMapping("/{id}/register")
    ResponseEntity<ApiResponse<InternationalConferenceResponseDTO>> registerConference(
            @PathVariable Integer id,
            @RequestParam(required = false) Integer userId,
            @RequestParam(required = false) String status,
            @RequestBody(required = false) ConferenceRegistrationRequestDTO request);
}
