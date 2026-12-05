package com.example.final_web.rest;

import com.example.final_web.common.APIConstants;
import com.example.final_web.common.ApiResponse;
import com.example.final_web.dto.PageResponse;
import com.example.final_web.dto.ResearchProjectRequestDTO;
import com.example.final_web.dto.ResearchProjectResponseDTO;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RequestMapping(APIConstants.PROJECTS_API)
public interface ResearchProjectRest {

    @GetMapping
    ResponseEntity<ApiResponse<PageResponse<ResearchProjectResponseDTO>>> getProjects(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String researchField,
            @RequestParam(required = false) String projectType,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String unit,
            @RequestParam(required = false) Integer year,
            @RequestParam(defaultValue = APIConstants.DEFAULT_PAGE_NUMBER) int page,
            @RequestParam(defaultValue = APIConstants.DEFAULT_PAGE_SIZE) int size,
            @RequestParam(defaultValue = "projectId") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDirection);

    @GetMapping("/{id}")
    ResponseEntity<ApiResponse<ResearchProjectResponseDTO>> getProjectById(@PathVariable Integer id);

    @PostMapping
    ResponseEntity<ApiResponse<ResearchProjectResponseDTO>> createProject(
            @Valid @RequestBody ResearchProjectRequestDTO request);

    @PutMapping("/{id}")
    ResponseEntity<ApiResponse<ResearchProjectResponseDTO>> updateProject(
            @PathVariable Integer id,
            @Valid @RequestBody ResearchProjectRequestDTO request);

    @DeleteMapping("/{id}")
    ResponseEntity<ApiResponse<Void>> deleteProject(@PathVariable Integer id);

    @PostMapping("/{id}/submit")
    ResponseEntity<ApiResponse<ResearchProjectResponseDTO>> submitForApproval(@PathVariable Integer id);

    @PostMapping("/{id}/approve")
    ResponseEntity<ApiResponse<ResearchProjectResponseDTO>> approveProject(@PathVariable Integer id);

    @PostMapping("/{id}/supplement")
    ResponseEntity<ApiResponse<ResearchProjectResponseDTO>> requestSupplement(
            @PathVariable Integer id,
            @RequestBody(required = false) Map<String, Object> body);
}
