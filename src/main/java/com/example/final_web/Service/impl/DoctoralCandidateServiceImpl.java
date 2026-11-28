package com.example.final_web.service.impl;
import com.example.final_web.dao.UserCrudDao;
import com.example.final_web.dao.DoctoralCandidateCrudDao;

import com.example.final_web.common.exception.DuplicateResourceException;
import com.example.final_web.common.PageResponse;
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
        if (candidateId == null) {
            throw new ResourceNotFoundException("ID nghiên cứu sinh không được để trống.");
        }
        DoctoralCandidate candidate = candidateCrudDao.findById(candidateId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy nghiên cứu sinh với ID: " + candidateId));

        if (Boolean.TRUE.equals(candidate.getIsDeleted())) {
            throw new ResourceNotFoundException("Nghiên cứu sinh với ID " + candidateId + " đã bị xóa khỏi hệ thống.");
        }
        return DoctoralCandidate.toDTO(candidate);
    }

    @Override
    public DoctoralCandidateDTO createCandidate(DoctoralCandidateDTO request) {
        if (request.getCandidateName() != null && request.getDissertationTitle() != null) {
            if (candidateRepository.existsByNameAndDissertation(request.getCandidateName().trim(), request.getDissertationTitle().trim())) {
                throw new DuplicateResourceException("Nghiên cứu sinh '" + request.getCandidateName() + "' với đề tài '" + request.getDissertationTitle() + "' đã tồn tại.");
            }
        }

        User primaryAdvisor = null;
        if (request.getPrimaryAdvisorId() != null) {
            primaryAdvisor = userCrudDao.findById(request.getPrimaryAdvisorId())
                    .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy cán bộ hướng dẫn chính với ID: " + request.getPrimaryAdvisorId()));
            if (Boolean.TRUE.equals(primaryAdvisor.getIsDeleted())) {
                throw new ResourceNotFoundException("Cán bộ hướng dẫn chính với ID " + request.getPrimaryAdvisorId() + " đã bị xóa.");
            }
        }
        DoctoralCandidate candidate = DoctoralCandidate.toEntity(request, primaryAdvisor);
        candidate.setIsDeleted(Boolean.FALSE);
        return DoctoralCandidate.toDTO(candidateCrudDao.save(candidate));
    }

    @Override
    public DoctoralCandidateDTO updateCandidate(Integer candidateId, DoctoralCandidateDTO request) {
        if (candidateId == null) {
            throw new ResourceNotFoundException("ID nghiên cứu sinh không được để trống.");
        }
        DoctoralCandidate candidate = candidateCrudDao.findById(candidateId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy nghiên cứu sinh với ID: " + candidateId));

        if (Boolean.TRUE.equals(candidate.getIsDeleted())) {
            throw new ResourceNotFoundException("Nghiên cứu sinh với ID " + candidateId + " đã bị xóa, không thể cập nhật.");
        }

        User primaryAdvisor = null;
        if (request.getPrimaryAdvisorId() != null) {
            primaryAdvisor = userCrudDao.findById(request.getPrimaryAdvisorId())
                    .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy cán bộ hướng dẫn chính với ID: " + request.getPrimaryAdvisorId()));
            if (Boolean.TRUE.equals(primaryAdvisor.getIsDeleted())) {
                throw new ResourceNotFoundException("Cán bộ hướng dẫn chính với ID " + request.getPrimaryAdvisorId() + " đã bị xóa.");
            }
        }
        DoctoralCandidate.updateEntity(candidate, request, primaryAdvisor);
        return DoctoralCandidate.toDTO(candidateCrudDao.save(candidate));
    }

    @Override
    public void deleteCandidate(Integer candidateId) {
        if (candidateId == null) {
            throw new ResourceNotFoundException("ID nghiên cứu sinh không được để trống.");
        }
        DoctoralCandidate candidate = candidateCrudDao.findById(candidateId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy nghiên cứu sinh với ID: " + candidateId));

        if (Boolean.TRUE.equals(candidate.getIsDeleted())) {
            throw new ResourceNotFoundException("Nghiên cứu sinh với ID " + candidateId + " đã bị xóa trước đó.");
        }

        // Soft delete (Xóa mềm)
        candidate.setIsDeleted(Boolean.TRUE);
        candidate.setResearchStatus("Đã xóa");
        candidateCrudDao.save(candidate);
    }
}
