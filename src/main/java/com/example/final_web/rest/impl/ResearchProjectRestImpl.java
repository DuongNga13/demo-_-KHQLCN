package com.example.final_web.rest.impl;

import com.example.final_web.common.ApiResponse;
import com.example.final_web.common.MessageConstants;
import com.example.final_web.dto.PageResponse;
import com.example.final_web.dto.ProjectFilterDTO;
import com.example.final_web.dto.ResearchProjectRequestDTO;
import com.example.final_web.dto.ResearchProjectResponseDTO;
import com.example.final_web.rest.ResearchProjectRest;
import com.example.final_web.service.ResearchProjectService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
public class ResearchProjectRestImpl implements ResearchProjectRest {

    private final ResearchProjectService projectService;

    public ResearchProjectRestImpl(ResearchProjectService projectService) {
        this.projectService = projectService;
    }

    @Override
    public ResponseEntity<ApiResponse<PageResponse<ResearchProjectResponseDTO>>> getProjects(
            String keyword, String researchField, String projectType, String status, String unit,
            Integer year, int page, int size, String sortBy, String sortDirection) {

        ProjectFilterDTO filter = new ProjectFilterDTO();
        filter.setKeyword(keyword);
        filter.setResearchField(researchField);
        filter.setProjectType(projectType);
        filter.setStatus(status);
        filter.setUnit(unit);
        filter.setYear(year);
        filter.setPage(page);
        filter.setSize(size);
        filter.setSortBy(sortBy);
        filter.setSortDirection(sortDirection);

        PageResponse<ResearchProjectResponseDTO> response = projectService.getProjects(filter);
        return ResponseEntity.ok(ApiResponse.ok(response));
    }

    @Override
    public ResponseEntity<ApiResponse<ResearchProjectResponseDTO>> getProjectById(Integer id) {
        ResearchProjectResponseDTO response = projectService.getProjectById(id);
        return ResponseEntity.ok(ApiResponse.ok(response));
    }

    @Override
    public ResponseEntity<ApiResponse<ResearchProjectResponseDTO>> createProject(ResearchProjectRequestDTO request) {
        ResearchProjectResponseDTO response = projectService.createProject(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok(MessageConstants.MSG_CREATED, response));
    }

    @Override
    public ResponseEntity<ApiResponse<ResearchProjectResponseDTO>> updateProject(Integer id, ResearchProjectRequestDTO request) {
        ResearchProjectResponseDTO response = projectService.updateProject(id, request);
        return ResponseEntity.ok(ApiResponse.ok(MessageConstants.MSG_UPDATED, response));
    }

    @Override
    public ResponseEntity<ApiResponse<Void>> deleteProject(Integer id) {
        projectService.deleteProject(id);
        return ResponseEntity.ok(ApiResponse.ok(MessageConstants.MSG_DELETED, null));
    }

    @Override
    public ResponseEntity<ApiResponse<ResearchProjectResponseDTO>> submitForApproval(Integer id) {
        ResearchProjectResponseDTO response = projectService.submitForApproval(id);
        return ResponseEntity.ok(ApiResponse.ok("Đề tài đã được gửi phê duyệt thành công", response));
    }

    @Override
    public ResponseEntity<ApiResponse<ResearchProjectResponseDTO>> approveProject(Integer id) {
        ResearchProjectResponseDTO response = projectService.approveProject(id);
        return ResponseEntity.ok(ApiResponse.ok(MessageConstants.MSG_UPDATED, response));
    }

    @Override
    public ResponseEntity<ApiResponse<ResearchProjectResponseDTO>> requestSupplement(Integer id, Map<String, Object> body) {
        String note = body != null && body.get("note") != null ? String.valueOf(body.get("note")) : "";
        ResearchProjectResponseDTO response = projectService.requestSupplement(id, note);
        return ResponseEntity.ok(ApiResponse.ok(MessageConstants.MSG_UPDATED, response));
    }
}
