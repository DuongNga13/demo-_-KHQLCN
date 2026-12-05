package com.example.final_web.rest;

import com.example.final_web.common.APIConstants;
import com.example.final_web.common.ApiResponse;
import com.example.final_web.dto.PageResponse;
import com.example.final_web.dto.ScientificPublicationRequestDTO;
import com.example.final_web.dto.ScientificPublicationResponseDTO;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RequestMapping(APIConstants.PUBLICATIONS_API)
public interface ScientificPublicationRest {

    @GetMapping
    ResponseEntity<ApiResponse<PageResponse<ScientificPublicationResponseDTO>>> getPublications(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String semesterYear,
            @RequestParam(required = false) String type,
            @RequestParam(required = false) String discipline,
            @RequestParam(defaultValue = APIConstants.DEFAULT_PAGE_NUMBER) int page,
            @RequestParam(defaultValue = APIConstants.DEFAULT_PAGE_SIZE) int size);

    @GetMapping("/{id}")
    ResponseEntity<ApiResponse<ScientificPublicationResponseDTO>> getPublicationById(@PathVariable Integer id);

    @PostMapping
    ResponseEntity<ApiResponse<ScientificPublicationResponseDTO>> createPublication(
            @Valid @RequestBody ScientificPublicationRequestDTO request);

    @PutMapping("/{id}")
    ResponseEntity<ApiResponse<ScientificPublicationResponseDTO>> updatePublication(
            @PathVariable Integer id,
            @Valid @RequestBody ScientificPublicationRequestDTO request);

    @DeleteMapping("/{id}")
    ResponseEntity<ApiResponse<Void>> deletePublication(@PathVariable Integer id);

    @PostMapping("/{id}/approve")
    ResponseEntity<ApiResponse<ScientificPublicationResponseDTO>> approvePublication(@PathVariable Integer id);

    @PostMapping("/{id}/supplement")
    ResponseEntity<ApiResponse<ScientificPublicationResponseDTO>> requestSupplement(
            @PathVariable Integer id,
            @RequestBody(required = false) Map<String, Object> body);
}
