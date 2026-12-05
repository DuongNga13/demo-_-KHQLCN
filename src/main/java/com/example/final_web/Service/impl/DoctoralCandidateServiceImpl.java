package com.example.final_web.service.impl;
import com.example.final_web.dao.UserCrudDao;
import com.example.final_web.common.MessageConstants;
import com.example.final_web.dao.DoctoralCandidateCrudDao;

import com.example.final_web.common.exception.DuplicateResourceException;
import com.example.final_web.dto.PageResponse;
import com.example.final_web.common.exception.ResourceNotFoundException;
import com.example.final_web.repository.DoctoralCandidateDAO;
import com.example.final_web.repository.UserDAO;
import com.example.final_web.dto.DoctoralCandidateDTO;
import com.example.final_web.entity.DoctoralCandidate;
import com.example.final_web.entity.User;
import com.example.final_web.service.DoctoralCandidateService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class DoctoralCandidateServiceImpl implements DoctoralCandidateService {

    private final DoctoralCandidateDAO candidateRepository;
    private final DoctoralCandidateCrudDao candidateCrudDao;
    private final UserDAO userRepository;
    private final UserCrudDao userCrudDao;

    public DoctoralCandidateServiceImpl(DoctoralCandidateDAO candidateRepository,
                                        UserDAO userRepository, DoctoralCandidateCrudDao candidateCrudDao, UserCrudDao userCrudDao) {
        this.candidateCrudDao = candidateCrudDao;
        this.userCrudDao = userCrudDao;
        this.candidateRepository = candidateRepository;
        this.userRepository = userRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<DoctoralCandidateDTO> getCandidates(String keyword, String cohort, String status, String dept, int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<DoctoralCandidate> candPage = candidateRepository.searchCandidates(keyword, cohort, status, dept, pageable);
        List<DoctoralCandidateDTO> dtos = candPage.getContent().stream()
                .map(DoctoralCandidate::toDTO)
                .toList();
        return PageResponse.of(candPage, dtos);
    }

    @Override
    @Transactional(readOnly = true)
    public DoctoralCandidateDTO getCandidateById(Integer candidateId) {
        return DoctoralCandidate.toDTO(findActiveCandidate(candidateId));
    }

    @Override
    public DoctoralCandidateDTO createCandidate(DoctoralCandidateDTO request) {
        if (request.getCandidateName() != null && request.getDissertationTitle() != null) {
            if (candidateRepository.existsByNameAndDissertation(request.getCandidateName().trim(), request.getDissertationTitle().trim())) {
                throw new DuplicateResourceException(MessageConstants.ERR_PHD_DUPLICATE);
            }
        }

        User primaryAdvisor = findActiveAdvisorIfPresent(request.getPrimaryAdvisorId());
        DoctoralCandidate candidate = DoctoralCandidate.toEntity(request, primaryAdvisor);
        candidate.setIsDeleted(Boolean.FALSE);
        return DoctoralCandidate.toDTO(candidateCrudDao.save(candidate));
    }

    @Override
    public DoctoralCandidateDTO updateCandidate(Integer candidateId, DoctoralCandidateDTO request) {
        DoctoralCandidate candidate = findActiveCandidate(candidateId);
        User primaryAdvisor = findActiveAdvisorIfPresent(request.getPrimaryAdvisorId());
        DoctoralCandidate.updateEntity(candidate, request, primaryAdvisor);
        return DoctoralCandidate.toDTO(candidateCrudDao.save(candidate));
    }

    @Override
    public DoctoralCandidateDTO approveCandidate(Integer candidateId) {
        DoctoralCandidate candidate = findActiveCandidate(candidateId);
        candidate.setResearchStatus("Đã phê duyệt");
        return DoctoralCandidate.toDTO(candidateCrudDao.save(candidate));
    }

    @Override
    public DoctoralCandidateDTO requestSupplement(Integer candidateId, String note) {
        DoctoralCandidate candidate = findActiveCandidate(candidateId);
        candidate.setResearchStatus("Cần bổ sung");
        if (note != null && !note.trim().isEmpty()) {
            candidate.setNotes(note.trim());
        }
        return DoctoralCandidate.toDTO(candidateCrudDao.save(candidate));
    }

    @Override
    public void deleteCandidate(Integer candidateId) {
        DoctoralCandidate candidate = findActiveCandidate(candidateId);
        candidate.setIsDeleted(Boolean.TRUE);
        candidate.setResearchStatus("Đã xóa");
        candidateCrudDao.save(candidate);
    }

    private DoctoralCandidate findActiveCandidate(Integer candidateId) {
        if (candidateId == null) {
            throw new ResourceNotFoundException(MessageConstants.ERR_COMMON_ID_REQUIRED);
        }
        DoctoralCandidate candidate = candidateCrudDao.findById(candidateId)
                .orElseThrow(() -> new ResourceNotFoundException(MessageConstants.withId(MessageConstants.ERR_PHD_001, candidateId)));
        if (Boolean.TRUE.equals(candidate.getIsDeleted())) {
            throw new ResourceNotFoundException(MessageConstants.withId(MessageConstants.ERR_PHD_DELETED_ID, candidateId));
        }
        return candidate;
    }

    private User findActiveAdvisorIfPresent(Integer advisorId) {
        if (advisorId == null) {
            return null;
        }
        User advisor = userCrudDao.findById(advisorId)
                .orElseThrow(() -> new ResourceNotFoundException(MessageConstants.withId(MessageConstants.ERR_EDU_007, advisorId)));
        if (Boolean.TRUE.equals(advisor.getIsDeleted())) {
            throw new ResourceNotFoundException(MessageConstants.withId(MessageConstants.ERR_USER_DELETED_ID, advisorId));
        }
        return advisor;
    }
}
