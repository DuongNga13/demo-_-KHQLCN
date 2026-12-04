package com.example.final_web.service.impl;
import com.example.final_web.dao.UserCrudDao;
import com.example.final_web.dao.PedagogicalCertificateCrudDao;
import com.example.final_web.dao.LecturerProfileCrudDao;

import com.example.final_web.common.exception.DuplicateResourceException;
import com.example.final_web.common.MessageConstants;
import com.example.final_web.dto.PageResponse;
import com.example.final_web.common.exception.ResourceNotFoundException;
import com.example.final_web.repository.LecturerProfileDAO;
import com.example.final_web.repository.PedagogicalCertificateDAO;
import com.example.final_web.repository.UserDAO;
import com.example.final_web.dto.LecturerProfileDTO;
import com.example.final_web.dto.PedagogicalCertificateDTO;
import com.example.final_web.entity.LecturerProfile;
import com.example.final_web.entity.PedagogicalCertificate;
import com.example.final_web.entity.User;
import com.example.final_web.service.LecturerProfileService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class LecturerProfileServiceImpl implements LecturerProfileService {

    private final LecturerProfileDAO profileRepository;
    private final LecturerProfileCrudDao profileCrudDao;
    private final PedagogicalCertificateDAO certRepository;
    private final PedagogicalCertificateCrudDao certCrudDao;
    private final UserDAO userRepository;
    private final UserCrudDao userCrudDao;

    public LecturerProfileServiceImpl(LecturerProfileDAO profileRepository,
                                      PedagogicalCertificateDAO certRepository,
                                      UserDAO userRepository, LecturerProfileCrudDao profileCrudDao, PedagogicalCertificateCrudDao certCrudDao, UserCrudDao userCrudDao) {
        this.profileCrudDao = profileCrudDao;
        this.certCrudDao = certCrudDao;
        this.userCrudDao = userCrudDao;
        this.profileRepository = profileRepository;
        this.certRepository = certRepository;
        this.userRepository = userRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<LecturerProfileDTO> getProfiles(String keyword, String title, int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<LecturerProfile> pageResult = profileRepository.searchProfiles(keyword, title, pageable);
        List<LecturerProfileDTO> dtos = pageResult.getContent().stream()
                .map(LecturerProfile::toDTO)
                .toList();
        return PageResponse.of(pageResult, dtos);
    }

    @Override
    @Transactional(readOnly = true)
    public LecturerProfileDTO getProfileByUserId(Integer userId) {
        if (userId == null) {
            throw new ResourceNotFoundException(MessageConstants.ERR_COMMON_ID_REQUIRED);
        }
        LecturerProfile profile = profileRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException(MessageConstants.withId(MessageConstants.ERR_EDU_009, userId)));

        if (Boolean.TRUE.equals(profile.getIsDeleted())) {
            throw new ResourceNotFoundException(MessageConstants.withId(MessageConstants.ERR_EDU_PROFILE_DELETED_ID, userId));
        }
        return LecturerProfile.toDTO(profile);
    }

    @Override
    public LecturerProfileDTO saveProfile(LecturerProfileDTO request) {
        User user;
        if (request.getUserId() != null) {
            user = userCrudDao.findById(request.getUserId())
                    .orElseThrow(() -> new ResourceNotFoundException(MessageConstants.withId(MessageConstants.ERR_USER_NOT_FOUND_ID, request.getUserId())));
            if (Boolean.TRUE.equals(user.getIsDeleted())) {
                throw new ResourceNotFoundException(MessageConstants.withId(MessageConstants.ERR_USER_DELETED_ID, request.getUserId()));
            }
        } else {
            String targetName = request.getFullName() != null ? request.getFullName().trim() : "";
            user = userRepository.findAll().stream()
                    .filter(u -> !Boolean.TRUE.equals(u.getIsDeleted()) && targetName.equalsIgnoreCase(u.getFullName()))
                    .findFirst()
                    .orElseGet(() -> {
                        String slug = "gv_" + System.currentTimeMillis() % 100000;
                        User newUser = User.builder()
                                .username(slug)
                                .email(slug + "@vju.edu.vn")
                                .passwordHash("password123")
                                .fullName(targetName.isEmpty() ? "Giảng viên mới" : targetName)
                                .role("Lecturer")
                                .status("Hoạt động")
                                .isDeleted(Boolean.FALSE)
                                .build();
                        return userCrudDao.save(newUser);
                    });
        }

        LecturerProfile profile = profileRepository.findByUserId(user.getUserId())
                .orElse(null);

        if (profile == null) {
            profile = LecturerProfile.toEntity(request, user);
            profile.setIsDeleted(Boolean.FALSE);
        } else {
            profile.setAcademicTitle(request.getAcademicTitle());
            profile.setPosition(request.getPosition());
            profile.setWorkUnit(request.getWorkUnit());
            profile.setSpecialization(request.getSpecialization());
            profile.setEnglishCertificate(request.getEnglishCertificate());
            profile.setEnglishCertDate(request.getEnglishCertDate());
            profile.setItCertificate(request.getItCertificate());
            profile.setItCertDate(request.getItCertDate());
            profile.setMainAuthorBookCount(request.getMainAuthorBookCount());
            profile.setCoAuthorBookCount(request.getCoAuthorBookCount());
            profile.setPhdGuidanceCount(request.getPhdGuidanceCount());
            profile.setBscGuidanceCount(request.getBscGuidanceCount());
            profile.setLeadProjectCount(request.getLeadProjectCount());
            profile.setJoinProjectCount(request.getJoinProjectCount());
            profile.setLecturerRank(request.getLecturerRank());
            profile.setPassportFullName(request.getPassportFullName());
            profile.setPassportType(request.getPassportType());
            profile.setPassportReturnPlace(request.getPassportReturnPlace());
            profile.setPassportDate(request.getPassportDate());
            profile.setIsDeleted(Boolean.FALSE);
        }

        return LecturerProfile.toDTO(profileCrudDao.save(profile));
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<PedagogicalCertificateDTO> getCertificates(String keyword, String qualification, String major, int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<PedagogicalCertificate> certPage = certRepository.searchCertificates(keyword, qualification, major, pageable);
        List<PedagogicalCertificateDTO> dtos = certPage.getContent().stream()
                .map(PedagogicalCertificate::toDTO)
                .toList();
        return PageResponse.of(certPage, dtos);
    }

    @Override
    public PedagogicalCertificateDTO createCertificate(PedagogicalCertificateDTO request) {
        if (request.getLecturerName() != null && request.getMajor() != null) {
            if (certRepository.existsByLecturerNameAndMajor(request.getLecturerName().trim(), request.getMajor().trim())) {
                throw new DuplicateResourceException(MessageConstants.ERR_EDU_CERT_DUPLICATE);
            }
        }

        User user = null;
        if (request.getUserId() != null) {
            user = userCrudDao.findById(request.getUserId())
                    .orElseThrow(() -> new ResourceNotFoundException(MessageConstants.withId(MessageConstants.ERR_USER_NOT_FOUND_ID, request.getUserId())));
            if (Boolean.TRUE.equals(user.getIsDeleted())) {
                throw new ResourceNotFoundException(MessageConstants.withId(MessageConstants.ERR_USER_DELETED_ID, request.getUserId()));
            }
        }
        PedagogicalCertificate cert = PedagogicalCertificate.toEntity(request, user);
        cert.setIsDeleted(Boolean.FALSE);
        return PedagogicalCertificate.toDTO(certCrudDao.save(cert));
    }

    @Override
    public PedagogicalCertificateDTO updateCertificate(Integer certId, PedagogicalCertificateDTO request) {
        PedagogicalCertificate cert = findActiveCertificate(certId);

        if (request.getLecturerName() != null) cert.setLecturerName(request.getLecturerName());
        if (request.getBirthDate() != null) cert.setBirthDate(request.getBirthDate());
        if (request.getHomeTown() != null) cert.setHomeTown(request.getHomeTown());
        if (request.getGender() != null) cert.setGender(request.getGender());
        if (request.getQualification() != null) cert.setQualification(request.getQualification());
        if (request.getMajor() != null) cert.setMajor(request.getMajor());
        if (request.getCareerStartYear() != null) cert.setCareerStartYear(request.getCareerStartYear());
        if (request.getPedagogicalCertStatus() != null) cert.setPedagogicalCertStatus(request.getPedagogicalCertStatus());
        if (request.getPedagogicalCertDate() != null) cert.setPedagogicalCertDate(request.getPedagogicalCertDate());
        if (request.getEduManagementCertStatus() != null) cert.setEduManagementCertStatus(request.getEduManagementCertStatus());
        if (request.getEduManagementCertDate() != null) cert.setEduManagementCertDate(request.getEduManagementCertDate());
        if (request.getBasicItCertStatus() != null) cert.setBasicItCertStatus(request.getBasicItCertStatus());
        if (request.getBasicItCertDate() != null) cert.setBasicItCertDate(request.getBasicItCertDate());
        if (request.getAdvancedItCertStatus() != null) cert.setAdvancedItCertStatus(request.getAdvancedItCertStatus());
        if (request.getAdvancedItCertDate() != null) cert.setAdvancedItCertDate(request.getAdvancedItCertDate());

        return PedagogicalCertificate.toDTO(certCrudDao.save(cert));
    }

    @Override
    public void deleteCertificate(Integer certId) {
        PedagogicalCertificate cert = findActiveCertificate(certId);
        cert.setIsDeleted(Boolean.TRUE);
        certCrudDao.save(cert);
    }

    private PedagogicalCertificate findActiveCertificate(Integer certId) {
        if (certId == null) {
            throw new ResourceNotFoundException(MessageConstants.ERR_COMMON_ID_REQUIRED);
        }
        PedagogicalCertificate cert = certCrudDao.findById(certId)
                .orElseThrow(() -> new ResourceNotFoundException(MessageConstants.withId(MessageConstants.ERR_EDU_010, certId)));
        if (Boolean.TRUE.equals(cert.getIsDeleted())) {
            throw new ResourceNotFoundException(MessageConstants.withId(MessageConstants.ERR_EDU_CERT_DELETED_ID, certId));
        }
        return cert;
    }
}
