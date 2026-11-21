package com.example.final_web.Rest;

import com.example.final_web.common.APIConstants;
import com.example.final_web.common.ApiResponse;
import com.example.final_web.common.MessageConstants;
import com.example.final_web.common.PageResponse;
import com.example.final_web.dto.ProjectFilterDTO;
import com.example.final_web.dto.ResearchProjectRequestDTO;
import com.example.final_web.dto.ResearchProjectResponseDTO;
import com.example.final_web.service.ResearchProjectService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping(APIConstants.PROJECTS_API)
@CrossOrigin(origins = "*")
public class ResearchProjectController {

    private final ResearchProjectService projectService;

    public ResearchProjectController(ResearchProjectService projectService) {
        this.projectService = projectService;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<PageResponse<ResearchProjectResponseDTO>>> getProjects(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String researchField,
            @RequestParam(required = false) String projectType,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String unit,
            @RequestParam(required = false) Integer year,
            @RequestParam(defaultValue = APIConstants.DEFAULT_PAGE_NUMBER) int page,
            @RequestParam(defaultValue = APIConstants.DEFAULT_PAGE_SIZE) int size,
            @RequestParam(defaultValue = "projectId") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDirection) {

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

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<ResearchProjectResponseDTO>> getProjectById(@PathVariable Integer id) {
        ResearchProjectResponseDTO response = projectService.getProjectById(id);
        return ResponseEntity.ok(ApiResponse.ok(response));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<ResearchProjectResponseDTO>> createProject(
            @Valid @RequestBody ResearchProjectRequestDTO request) {
        ResearchProjectResponseDTO response = projectService.createProject(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok(MessageConstants.MSG_CREATED, response));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<ResearchProjectResponseDTO>> updateProject(
            @PathVariable Integer id,
            @Valid @RequestBody ResearchProjectRequestDTO request) {
        ResearchProjectResponseDTO response = projectService.updateProject(id, request);
        return ResponseEntity.ok(ApiResponse.ok(MessageConstants.MSG_UPDATED, response));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteProject(@PathVariable Integer id) {
        projectService.deleteProject(id);
        return ResponseEntity.ok(ApiResponse.ok(MessageConstants.MSG_DELETED, null));
    }

    @PostMapping("/{id}/submit")
    public ResponseEntity<ApiResponse<ResearchProjectResponseDTO>> submitForApproval(@PathVariable Integer id) {
        ResearchProjectResponseDTO response = projectService.submitForApproval(id);
        return ResponseEntity.ok(ApiResponse.ok("Đề tài đã được gửi phê duyệt thành công", response));
    }
}
