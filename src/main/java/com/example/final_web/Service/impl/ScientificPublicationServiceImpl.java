package com.example.final_web.service.impl;
import com.example.final_web.dao.ResearchProjectCrudDao;
import com.example.final_web.dao.ScientificPublicationCrudDao;

import com.example.final_web.common.exception.DuplicateResourceException;
import com.example.final_web.common.MessageConstants;
import com.example.final_web.dto.PageResponse;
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
        return ScientificPublication.toDTO(findActivePublication(publicationId));
    }

    @Override
    public ScientificPublicationResponseDTO createPublication(ScientificPublicationRequestDTO request) {
        if (request.getTitle() != null && !request.getTitle().trim().isEmpty()) {
            if (publicationRepository.existsByTitle(request.getTitle().trim())) {
                throw new DuplicateResourceException(MessageConstants.ERR_PUB_DUPLICATE);
            }
        }

        ResearchProject project = findActiveProjectIfPresent(request.getProjectId());
        ScientificPublication pub = ScientificPublication.toEntity(request, project);
        pub.setIsDeleted(Boolean.FALSE);
        pub.setStatus((pub.getEvidenceFileUrl() != null && !pub.getEvidenceFileUrl().trim().isEmpty())
                ? "Đã cập nhật" : "Cần bổ sung");

        return ScientificPublication.toDTO(publicationCrudDao.save(pub));
    }

    @Override
    public ScientificPublicationResponseDTO updatePublication(Integer publicationId, ScientificPublicationRequestDTO request) {
        ScientificPublication pub = findActivePublication(publicationId);
        ResearchProject project = findActiveProjectIfPresent(request.getProjectId());
        ScientificPublication.updateEntity(pub, request, project);

        pub.setStatus((pub.getEvidenceFileUrl() != null && !pub.getEvidenceFileUrl().trim().isEmpty())
                ? "Đã cập nhật" : "Cần bổ sung");

        return ScientificPublication.toDTO(publicationCrudDao.save(pub));
    }

    @Override
    public ScientificPublicationResponseDTO approvePublication(Integer publicationId) {
        ScientificPublication pub = findActivePublication(publicationId);
        pub.setStatus("Đã phê duyệt");
        return ScientificPublication.toDTO(publicationCrudDao.save(pub));
    }

    @Override
    public ScientificPublicationResponseDTO requestSupplement(Integer publicationId, String note) {
        ScientificPublication pub = findActivePublication(publicationId);
        pub.setStatus("Cần bổ sung");
        return ScientificPublication.toDTO(publicationCrudDao.save(pub));
    }

    @Override
    public void deletePublication(Integer publicationId) {
        ScientificPublication pub = findActivePublication(publicationId);
        pub.setIsDeleted(Boolean.TRUE);
        pub.setStatus("Đã xóa");
        publicationCrudDao.save(pub);
    }

    private ScientificPublication findActivePublication(Integer publicationId) {
        if (publicationId == null) {
            throw new ResourceNotFoundException(MessageConstants.ERR_COMMON_ID_REQUIRED);
        }
        ScientificPublication pub = publicationCrudDao.findById(publicationId)
                .orElseThrow(() -> new ResourceNotFoundException(MessageConstants.withId(MessageConstants.ERR_PUB_001, publicationId)));
        if (Boolean.TRUE.equals(pub.getIsDeleted())) {
            throw new ResourceNotFoundException(MessageConstants.withId(MessageConstants.ERR_PUB_DELETED_ID, publicationId));
        }
        return pub;
    }

    private ResearchProject findActiveProjectIfPresent(Integer projectId) {
        if (projectId == null) {
            return null;
        }
        ResearchProject project = projectCrudDao.findById(projectId)
                .orElseThrow(() -> new ResourceNotFoundException(MessageConstants.withId(MessageConstants.ERR_DT_001, projectId)));
        if (Boolean.TRUE.equals(project.getIsDeleted())) {
            throw new ResourceNotFoundException(MessageConstants.withId(MessageConstants.ERR_DT_DELETED_ID, projectId));
        }
        return project;
    }
}
