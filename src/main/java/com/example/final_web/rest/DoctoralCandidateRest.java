package com.example.final_web.rest;

import com.example.final_web.common.APIConstants;
import com.example.final_web.common.ApiResponse;
import com.example.final_web.dto.DoctoralCandidateDTO;
import com.example.final_web.dto.PageResponse;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RequestMapping(APIConstants.CANDIDATES_API)
public interface DoctoralCandidateRest {

    @GetMapping
    ResponseEntity<ApiResponse<PageResponse<DoctoralCandidateDTO>>> getCandidates(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String cohort,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String dept,
            @RequestParam(defaultValue = APIConstants.DEFAULT_PAGE_NUMBER) int page,
            @RequestParam(defaultValue = APIConstants.DEFAULT_PAGE_SIZE) int size);

    @GetMapping("/{id}")
    ResponseEntity<ApiResponse<DoctoralCandidateDTO>> getCandidateById(@PathVariable Integer id);

    @PostMapping
    ResponseEntity<ApiResponse<DoctoralCandidateDTO>> createCandidate(@Valid @RequestBody DoctoralCandidateDTO request);

    @PutMapping("/{id}")
    ResponseEntity<ApiResponse<DoctoralCandidateDTO>> updateCandidate(
            @PathVariable Integer id,
            @Valid @RequestBody DoctoralCandidateDTO request);

    @DeleteMapping("/{id}")
    ResponseEntity<ApiResponse<Void>> deleteCandidate(@PathVariable Integer id);

    @PostMapping("/{id}/approve")
    ResponseEntity<ApiResponse<DoctoralCandidateDTO>> approveCandidate(@PathVariable Integer id);

    @PostMapping("/{id}/supplement")
    ResponseEntity<ApiResponse<DoctoralCandidateDTO>> requestSupplement(
            @PathVariable Integer id,
            @RequestBody(required = false) Map<String, Object> body);
}
