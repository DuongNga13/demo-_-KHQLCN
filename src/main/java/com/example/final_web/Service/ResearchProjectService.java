package com.example.final_web.service;

import com.example.final_web.dto.PageResponse;
import com.example.final_web.dto.ProjectFilterDTO;
import com.example.final_web.dto.ResearchProjectRequestDTO;
import com.example.final_web.dto.ResearchProjectResponseDTO;

public interface ResearchProjectService {
    PageResponse<ResearchProjectResponseDTO> getProjects(ProjectFilterDTO filter);
    ResearchProjectResponseDTO getProjectById(Integer projectId);
    ResearchProjectResponseDTO createProject(ResearchProjectRequestDTO request);
    ResearchProjectResponseDTO updateProject(Integer projectId, ResearchProjectRequestDTO request);
    void deleteProject(Integer projectId);
    ResearchProjectResponseDTO submitForApproval(Integer projectId);
    ResearchProjectResponseDTO approveProject(Integer projectId);
    ResearchProjectResponseDTO requestSupplement(Integer projectId, String note);
}
