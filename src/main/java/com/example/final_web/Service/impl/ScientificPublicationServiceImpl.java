package com.example.final_web.service.impl;
import com.example.final_web.dao.ResearchProjectCrudDao;
import com.example.final_web.dao.ScientificPublicationCrudDao;

import com.example.final_web.common.exception.DuplicateResourceException;
import com.example.final_web.common.MessageConstants;
import com.example.final_web.common.PageResponse;
import com.example.final_web.common.exception.ResourceNotFoundException;
import com.example.final_web.repository.ResearchProjectDAO;
import com.example.final_web.repository.ScientificPublicationDAO;
import com.example.final_web.dto.ScientificPublicationRequestDTO;
import com.example.final_web.dto.ScientificPublicationResponseDTO;
import com.example.final_web.entity.ResearchProject;
import com.example.final_web.entity.ScientificPublication;
import com.example.final_web.service.ScientificPublicationService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class ScientificPublicationServiceImpl implements ScientificPublicationService {

    private final ScientificPublicationDAO publicationRepository;
    private final ScientificPublicationCrudDao publicationCrudDao;
    private final ResearchProjectDAO projectRepository;
    private final ResearchProjectCrudDao projectCrudDao;

    public ScientificPublicationServiceImpl(ScientificPublicationDAO publicationRepository,
                                            ResearchProjectDAO projectRepository, ScientificPublicationCrudDao publicationCrudDao, ResearchProjectCrudDao projectCrudDao) {
        this.publicationCrudDao = publicationCrudDao;
        this.projectCrudDao = projectCrudDao;
        this.publicationRepository = publicationRepository;
        this.projectRepository = projectRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<ScientificPublicationResponseDTO> getPublications(String keyword, String semesterYear, String type, String discipline, int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("publicationId").descending());
        Page<ScientificPublication> pubPage = publicationRepository.searchPublications(keyword, semesterYear, type, discipline, pageable);
        List<ScientificPublicationResponseDTO> dtos = pubPage.getContent().stream()
                .map(ScientificPublication::toDTO)
                .toList();
        return PageResponse.of(pubPage, dtos);
    }

    @Override
    @Transactional(readOnly = true)
    public ScientificPublicationResponseDTO getPublicationById(Integer publicationId) {
        if (publicationId == null) {
            throw new ResourceNotFoundException("ID bài báo / công bố không được để trống.");
        }
        ScientificPublication pub = publicationCrudDao.findById(publicationId)
                .orElseThrow(() -> new ResourceNotFoundException(MessageConstants.ERR_PUB_001 + ": " + publicationId));

        if (Boolean.TRUE.equals(pub.getIsDeleted())) {
            throw new ResourceNotFoundException("Công bố khoa học với ID " + publicationId + " đã bị xóa khỏi hệ thống.");
        }
        return ScientificPublication.toDTO(pub);
    }

    @Override
    public ScientificPublicationResponseDTO createPublication(ScientificPublicationRequestDTO request) {
        if (request.getTitle() != null && !request.getTitle().trim().isEmpty()) {
            if (publicationRepository.existsByTitle(request.getTitle().trim())) {
                throw new DuplicateResourceException("Công bố khoa học / bài báo với tiêu đề '" + request.getTitle() + "' đã tồn tại.");
            }
        }

        ResearchProject project = null;
        if (request.getProjectId() != null) {
            project = projectCrudDao.findById(request.getProjectId())
                    .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy đề tài liên kết với ID: " + request.getProjectId()));
            if (Boolean.TRUE.equals(project.getIsDeleted())) {
                throw new ResourceNotFoundException("Đề tài liên kết với ID " + request.getProjectId() + " đã bị xóa.");
            }
        }
        ScientificPublication pub = ScientificPublication.toEntity(request, project);
        pub.setIsDeleted(Boolean.FALSE);

        // Quy tắc BA: có file minh chứng thì "Đã cập nhật", chưa có thì "Cần bổ sung"
        if (pub.getEvidenceFileUrl() != null && !pub.getEvidenceFileUrl().trim().isEmpty()) {
            pub.setStatus("Đã cập nhật");
        } else {
            pub.setStatus("Cần bổ sung");
        }

        return ScientificPublication.toDTO(publicationCrudDao.save(pub));
    }

    @Override
    public ScientificPublicationResponseDTO updatePublication(Integer publicationId, ScientificPublicationRequestDTO request) {
        if (publicationId == null) {
            throw new ResourceNotFoundException("ID bài báo / công bố không được để trống.");
        }
        ScientificPublication pub = publicationCrudDao.findById(publicationId)
                .orElseThrow(() -> new ResourceNotFoundException(MessageConstants.ERR_PUB_001 + ": " + publicationId));

        if (Boolean.TRUE.equals(pub.getIsDeleted())) {
            throw new ResourceNotFoundException("Công bố khoa học với ID " + publicationId + " đã bị xóa, không thể cập nhật.");
        }

        ResearchProject project = null;
        if (request.getProjectId() != null) {
            project = projectCrudDao.findById(request.getProjectId())
                    .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy đề tài liên kết với ID: " + request.getProjectId()));
            if (Boolean.TRUE.equals(project.getIsDeleted())) {
                throw new ResourceNotFoundException("Đề tài liên kết với ID " + request.getProjectId() + " đã bị xóa.");
            }
        }
        ScientificPublication.updateEntity(pub, request, project);

        // Quy tắc BA: cập nhật trạng thái minh chứng
        if (pub.getEvidenceFileUrl() != null && !pub.getEvidenceFileUrl().trim().isEmpty()) {
            pub.setStatus("Đã cập nhật");
        } else {
            pub.setStatus("Cần bổ sung");
        }

        return ScientificPublication.toDTO(publicationCrudDao.save(pub));
    }

    @Override
    public void deletePublication(Integer publicationId) {
        if (publicationId == null) {
            throw new ResourceNotFoundException("ID bài báo / công bố không được để trống.");
        }
        ScientificPublication pub = publicationCrudDao.findById(publicationId)
                .orElseThrow(() -> new ResourceNotFoundException(MessageConstants.ERR_PUB_001 + ": " + publicationId));

        if (Boolean.TRUE.equals(pub.getIsDeleted())) {
            throw new ResourceNotFoundException("Công bố khoa học với ID " + publicationId + " đã bị xóa trước đó.");
        }

        // Soft Delete (Xóa mềm)
        pub.setIsDeleted(Boolean.TRUE);
        pub.setStatus("Đã xóa");
        publicationCrudDao.save(pub);
    }
}
