package com.example.final_web.service.impl;
import com.example.final_web.dao.InternationalConferenceCrudDao;

import com.example.final_web.common.exception.DuplicateResourceException;
import com.example.final_web.common.MessageConstants;
import com.example.final_web.common.PageResponse;
import com.example.final_web.common.exception.ResourceNotFoundException;
import com.example.final_web.repository.InternationalConferenceDAO;
import com.example.final_web.dto.InternationalConferenceRequestDTO;
import com.example.final_web.dto.InternationalConferenceResponseDTO;
import com.example.final_web.entity.InternationalConference;
import com.example.final_web.service.InternationalConferenceService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class InternationalConferenceServiceImpl implements InternationalConferenceService {

    private final InternationalConferenceDAO conferenceRepository;
    private final InternationalConferenceCrudDao conferenceCrudDao;

    public InternationalConferenceServiceImpl(InternationalConferenceDAO conferenceRepository, InternationalConferenceCrudDao conferenceCrudDao) {
        this.conferenceCrudDao = conferenceCrudDao;
        this.conferenceRepository = conferenceRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<InternationalConferenceResponseDTO> getConferences(String keyword, String academicYear, String field, String resolutionStatus, int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("startDate").ascending());
        Page<InternationalConference> confPage = conferenceRepository.searchConferences(keyword, academicYear, field, resolutionStatus, pageable);
        List<InternationalConferenceResponseDTO> dtos = confPage.getContent().stream()
                .map(InternationalConference::toDTO)
                .toList();
        return PageResponse.of(confPage, dtos);
    }

    @Override
    @Transactional(readOnly = true)
    public InternationalConferenceResponseDTO getConferenceById(Integer conferenceId) {
        return InternationalConference.toDTO(findActiveConference(conferenceId));
    }

    @Override
    public InternationalConferenceResponseDTO createConference(InternationalConferenceRequestDTO request) {
        if (request.getConferenceName() != null && request.getStartDate() != null) {
            if (conferenceRepository.existsByNameAndStartDate(request.getConferenceName().trim(), request.getStartDate())) {
                throw new DuplicateResourceException(MessageConstants.ERR_CONF_DUPLICATE);
            }
        }
        InternationalConference conf = InternationalConference.toEntity(request);
        conf.setIsDeleted(Boolean.FALSE);
        return InternationalConference.toDTO(conferenceCrudDao.save(conf));
    }

    @Override
    public InternationalConferenceResponseDTO updateConference(Integer conferenceId, InternationalConferenceRequestDTO request) {
        InternationalConference conf = findActiveConference(conferenceId);
        InternationalConference.updateEntity(conf, request);
        return InternationalConference.toDTO(conferenceCrudDao.save(conf));
    }

    @Override
    public void deleteConference(Integer conferenceId) {
        InternationalConference conf = findActiveConference(conferenceId);
        conf.setIsDeleted(Boolean.TRUE);
        conf.setResolutionStatus("Đã xóa");
        conferenceCrudDao.save(conf);
    }

    private InternationalConference findActiveConference(Integer conferenceId) {
        if (conferenceId == null) {
            throw new ResourceNotFoundException(MessageConstants.ERR_COMMON_ID_REQUIRED);
        }
        InternationalConference conf = conferenceCrudDao.findById(conferenceId)
                .orElseThrow(() -> new ResourceNotFoundException(MessageConstants.withId(MessageConstants.ERR_CONF_001, conferenceId)));
        if (Boolean.TRUE.equals(conf.getIsDeleted())) {
            throw new ResourceNotFoundException(MessageConstants.withId(MessageConstants.ERR_CONF_DELETED_ID, conferenceId));
        }
        return conf;
    }
}
