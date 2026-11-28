package com.example.final_web.service.impl;
import com.example.final_web.dao.UserCrudDao;
import com.example.final_web.dao.ResearchProjectCrudDao;

import com.example.final_web.common.exception.BadRequestException;
import com.example.final_web.common.exception.DuplicateResourceException;
import com.example.final_web.common.MessageConstants;
import com.example.final_web.common.PageResponse;
import com.example.final_web.common.exception.ResourceNotFoundException;
import com.example.final_web.repository.ResearchProjectDAO;
import com.example.final_web.repository.UserDAO;
import com.example.final_web.dto.ProjectFilterDTO;
import com.example.final_web.dto.ResearchProjectRequestDTO;
import com.example.final_web.dto.ResearchProjectResponseDTO;
import com.example.final_web.entity.ResearchProject;
import com.example.final_web.entity.User;
import com.example.final_web.dao.CustomProjectDao;
import com.example.final_web.service.ResearchProjectService;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class ResearchProjectServiceImpl implements ResearchProjectService {

    private final ResearchProjectDAO projectRepository;
    private final ResearchProjectCrudDao projectCrudDao;
    private final CustomProjectDao customProjectDao;
    private final UserDAO userRepository;
    private final UserCrudDao userCrudDao;

    public ResearchProjectServiceImpl(ResearchProjectDAO projectRepository,
                                      CustomProjectDao customProjectDao,
                                      UserDAO userRepository, ResearchProjectCrudDao projectCrudDao, UserCrudDao userCrudDao) {
        this.projectCrudDao = projectCrudDao;
        this.userCrudDao = userCrudDao;
        this.projectRepository = projectRepository;
        this.customProjectDao = customProjectDao;
        this.userRepository = userRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<ResearchProjectResponseDTO> getProjects(ProjectFilterDTO filter) {
        Page<ResearchProject> page = customProjectDao.findProjectsByDynamicCriteria(filter);
        List<ResearchProjectResponseDTO> dtos = page.getContent().stream()
                .map(ResearchProject::toDTO)
                .toList();
        return PageResponse.of(page, dtos);
    }

    @Override
    @Transactional(readOnly = true)
    public ResearchProjectResponseDTO getProjectById(Integer projectId) {
        if (projectId == null) {
            throw new ResourceNotFoundException("Mã ID đề tài không được để trống.");
        }
        ResearchProject project = projectCrudDao.findById(projectId)
                .orElseThrow(() -> new ResourceNotFoundException(MessageConstants.ERR_DT_001 + ": " + projectId));

        if (Boolean.TRUE.equals(project.getIsDeleted())) {
            throw new ResourceNotFoundException("Đề tài với ID " + projectId + " đã bị xóa khỏi hệ thống.");
        }
        return ResearchProject.toDTO(project);
    }

    @Override
    public ResearchProjectResponseDTO createProject(ResearchProjectRequestDTO request) {
        validateProjectBusinessRules(request);

        if (request.getProjectCode() != null && !request.getProjectCode().trim().isEmpty()) {
            if (projectRepository.existsByProjectCode(request.getProjectCode().trim())) {
                throw new DuplicateResourceException(MessageConstants.ERR_DT_002 + " (Mã đề tài '" + request.getProjectCode() + "' đã tồn tại)");
            }
        }

        User leadResearcher = null;
        if (request.getLeadResearcherId() != null) {
            leadResearcher = userCrudDao.findById(request.getLeadResearcherId())
                    .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy chủ nhiệm đề tài với ID: " + request.getLeadResearcherId()));
            if (Boolean.TRUE.equals(leadResearcher.getIsDeleted())) {
                throw new ResourceNotFoundException("Chủ nhiệm đề tài với ID " + request.getLeadResearcherId() + " đã bị xóa.");
            }
        }
        ResearchProject project = ResearchProject.toEntity(request, leadResearcher);
        project.setIsDeleted(Boolean.FALSE);
        return ResearchProject.toDTO(projectCrudDao.save(project));
    }

    @Override
    public ResearchProjectResponseDTO updateProject(Integer projectId, ResearchProjectRequestDTO request) {
        if (projectId == null) {
            throw new ResourceNotFoundException("Mã ID đề tài không được để trống.");
        }
        ResearchProject project = projectCrudDao.findById(projectId)
                .orElseThrow(() -> new ResourceNotFoundException(MessageConstants.ERR_DT_001 + ": " + projectId));

        if (Boolean.TRUE.equals(project.getIsDeleted())) {
            throw new ResourceNotFoundException("Đề tài với ID " + projectId + " đã bị xóa, không thể cập nhật.");
        }

        validateProjectBusinessRules(request);

        if (request.getProjectCode() != null && !request.getProjectCode().equals(project.getProjectCode())) {
            if (projectRepository.existsByProjectCode(request.getProjectCode())) {
                throw new DuplicateResourceException(MessageConstants.ERR_DT_002 + " (Mã đề tài '" + request.getProjectCode() + "' đã tồn tại)");
            }
        }

        User leadResearcher = null;
        if (request.getLeadResearcherId() != null) {
            leadResearcher = userCrudDao.findById(request.getLeadResearcherId())
                    .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy chủ nhiệm đề tài với ID: " + request.getLeadResearcherId()));
            if (Boolean.TRUE.equals(leadResearcher.getIsDeleted())) {
                throw new ResourceNotFoundException("Chủ nhiệm đề tài với ID " + request.getLeadResearcherId() + " đã bị xóa.");
            }
        }
        ResearchProject.updateEntity(project, request, leadResearcher);
        return ResearchProject.toDTO(projectCrudDao.save(project));
    }

    @Override
    public void deleteProject(Integer projectId) {
        if (projectId == null) {
            throw new ResourceNotFoundException("Mã ID đề tài không được để trống.");
        }
        ResearchProject project = projectCrudDao.findById(projectId)
                .orElseThrow(() -> new ResourceNotFoundException(MessageConstants.ERR_DT_001 + ": " + projectId));

        if (Boolean.TRUE.equals(project.getIsDeleted())) {
            throw new ResourceNotFoundException("Đề tài với ID " + projectId + " đã bị xóa trước đó.");
        }

        if ("Đang thực hiện".equalsIgnoreCase(project.getStatus())) {
            throw new BadRequestException(MessageConstants.ERR_DT_003);
        }

        // Soft Delete (Xóa mềm)
        project.setIsDeleted(Boolean.TRUE);
        project.setStatus("Đã xóa");
        projectCrudDao.save(project);
    }

    @Override
    public ResearchProjectResponseDTO submitForApproval(Integer projectId) {
        if (projectId == null) {
            throw new ResourceNotFoundException("Mã ID đề tài không được để trống.");
        }
        ResearchProject project = projectCrudDao.findById(projectId)
                .orElseThrow(() -> new ResourceNotFoundException(MessageConstants.ERR_DT_001 + ": " + projectId));

        if (Boolean.TRUE.equals(project.getIsDeleted())) {
            throw new ResourceNotFoundException("Đề tài với ID " + projectId + " đã bị xóa, không thể gửi phê duyệt.");
        }

        project.setStatus("Chờ phê duyệt");
        return ResearchProject.toDTO(projectCrudDao.save(project));
    }

    /**
     * Kiểm tra các ràng buộc nghiệp vụ theo tài liệu BA:
     * 1. Ngày kết thúc dự kiến phải sau ngày bắt đầu
     * 2. Ngày báo cáo / nghiệm thu không được trước ngày bắt đầu
     * 3. Xếp loại chỉ được nhập khi tình trạng đã nghiệm thu / hoàn thành
     */
    private void validateProjectBusinessRules(ResearchProjectRequestDTO request) {
        if (request.getStartDate() != null && request.getEndDate() != null) {
            if (request.getEndDate().isBefore(request.getStartDate())) {
                throw new BadRequestException("Ngày kết thúc dự kiến phải sau ngày bắt đầu thực hiện đề tài.");
            }
        }
        if (request.getStartDate() != null && request.getExpectedReportDate() != null) {
            if (request.getExpectedReportDate().isBefore(request.getStartDate())) {
                throw new BadRequestException("Ngày báo cáo dự kiến không được trước ngày bắt đầu đề tài.");
            }
        }
        if (request.getStartDate() != null && request.getAcceptanceDate() != null) {
            if (request.getAcceptanceDate().isBefore(request.getStartDate())) {
                throw new BadRequestException("Ngày nghiệm thu không được trước ngày bắt đầu đề tài.");
            }
        }
        // Xếp loại chỉ được nhập khi tình trạng là "Đã nghiệm thu" hoặc "Hoàn thành"
        if (request.getRanking() != null && !request.getRanking().trim().isEmpty()
                && !"Chưa xếp loại".equalsIgnoreCase(request.getRanking().trim())) {
            String status = request.getStatus() != null ? request.getStatus().trim() : "";
            if (!"Đã nghiệm thu".equalsIgnoreCase(status) && !"Hoàn thành".equalsIgnoreCase(status)) {
                throw new BadRequestException("Xếp loại đề tài chỉ được nhập sau khi đề tài đã được nghiệm thu hoặc hoàn thành.");
            }
        }
    }
}
