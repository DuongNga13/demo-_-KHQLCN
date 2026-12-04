package com.example.final_web.service.impl;

import com.example.final_web.common.MessageConstants;
import com.example.final_web.common.exception.BadRequestException;
import com.example.final_web.common.exception.DuplicateResourceException;
import com.example.final_web.common.exception.ResourceNotFoundException;
import com.example.final_web.dao.InternationalConferenceCrudDao;
import com.example.final_web.dao.UserCrudDao;
import com.example.final_web.dto.InternationalConferenceRequestDTO;
import com.example.final_web.dto.InternationalConferenceResponseDTO;
import com.example.final_web.dto.PageResponse;
import com.example.final_web.entity.ConferenceRegistration;
import com.example.final_web.entity.InternationalConference;
import com.example.final_web.entity.User;
import com.example.final_web.repository.ConferenceRegistrationDAO;
import com.example.final_web.repository.InternationalConferenceDAO;
import com.example.final_web.service.InternationalConferenceService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@Transactional
public class InternationalConferenceServiceImpl implements InternationalConferenceService {

    private static final Set<String> VALID_REGISTRATION_STATUSES = Set.of(
            ConferenceRegistration.STATUS_REGISTER,
            ConferenceRegistration.STATUS_REGISTERED,
            ConferenceRegistration.STATUS_REJECTED
    );

    private final InternationalConferenceDAO conferenceRepository;
    private final InternationalConferenceCrudDao conferenceCrudDao;
    private final ConferenceRegistrationDAO registrationRepository;
    private final UserCrudDao userCrudDao;

    public InternationalConferenceServiceImpl(InternationalConferenceDAO conferenceRepository,
                                              InternationalConferenceCrudDao conferenceCrudDao,
                                              ConferenceRegistrationDAO registrationRepository,
                                              UserCrudDao userCrudDao) {
        this.conferenceCrudDao = conferenceCrudDao;
        this.conferenceRepository = conferenceRepository;
        this.registrationRepository = registrationRepository;
        this.userCrudDao = userCrudDao;
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<InternationalConferenceResponseDTO> getConferences(String keyword, String academicYear, String field, String resolutionStatus, Integer userId, int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("startDate").ascending());
        Page<InternationalConference> confPage = conferenceRepository.searchConferences(keyword, academicYear, field, resolutionStatus, pageable);

        Map<Integer, String> userRegistrations = userId == null
                ? Map.of()
                : registrationRepository.findByUserUserId(userId).stream()
                        .collect(Collectors.toMap(
                                r -> r.getConference().getConferenceId(),
                                ConferenceRegistration::getStatus,
                                (a, b) -> b
                        ));

        List<InternationalConferenceResponseDTO> dtos = confPage.getContent().stream()
                .map(conf -> {
                    InternationalConferenceResponseDTO dto = InternationalConference.toDTO(conf);
                    dto.setRegistrationStatus(userRegistrations.getOrDefault(conf.getConferenceId(), ConferenceRegistration.STATUS_REGISTER));
                    return dto;
                })
                .toList();
        return PageResponse.of(confPage, dtos);
    }

    @Override
    @Transactional(readOnly = true)
    public InternationalConferenceResponseDTO getConferenceById(Integer conferenceId, Integer userId) {
        InternationalConference conf = findActiveConference(conferenceId);
        InternationalConferenceResponseDTO dto = InternationalConference.toDTO(conf);
        String regStatus = ConferenceRegistration.STATUS_REGISTER;
        if (userId != null) {
            regStatus = registrationRepository.findByConferenceConferenceIdAndUserUserId(conferenceId, userId)
                    .map(ConferenceRegistration::getStatus)
                    .orElse(ConferenceRegistration.STATUS_REGISTER);
        }
        dto.setRegistrationStatus(regStatus);
        return dto;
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
        InternationalConferenceResponseDTO dto = InternationalConference.toDTO(conferenceCrudDao.save(conf));
        dto.setRegistrationStatus(ConferenceRegistration.STATUS_REGISTER);
        return dto;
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

    @Override
    public InternationalConferenceResponseDTO registerConference(Integer conferenceId, Integer userId, String status) {
        if (userId == null) {
            throw new BadRequestException("userId là bắt buộc khi đăng ký hội thảo");
        }
        InternationalConference conf = findActiveConference(conferenceId);
        User user = userCrudDao.findById(userId)
                .filter(u -> !Boolean.TRUE.equals(u.getIsDeleted()))
                .orElseThrow(() -> new ResourceNotFoundException(MessageConstants.withId(MessageConstants.ERR_USER_NOT_FOUND_ID, userId)));

        String targetStatus = (status == null || status.isBlank())
                ? ConferenceRegistration.STATUS_REGISTERED
                : status.trim();

        if (!VALID_REGISTRATION_STATUSES.contains(targetStatus)) {
            throw new BadRequestException("Trạng thái đăng ký không hợp lệ. Chỉ chấp nhận: Đăng ký, Đã đăng ký, Từ chối");
        }

        ConferenceRegistration registration = registrationRepository
                .findByConferenceConferenceIdAndUserUserId(conferenceId, userId)
                .orElseGet(() -> ConferenceRegistration.builder()
                        .conference(conf)
                        .user(user)
                        .build());

        registration.setStatus(targetStatus);
        registration.setRegisteredAt(LocalDateTime.now());
        registrationRepository.save(registration);

        InternationalConferenceResponseDTO dto = InternationalConference.toDTO(conf);
        dto.setRegistrationStatus(targetStatus);
        return dto;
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
