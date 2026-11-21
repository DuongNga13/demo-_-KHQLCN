package com.example.final_web.service.impl;

import com.example.final_web.common.exception.DuplicateResourceException;
import com.example.final_web.common.PageResponse;
import com.example.final_web.common.exception.ResourceNotFoundException;
import com.example.final_web.DAO.LecturerProfileRepository;
import com.example.final_web.DAO.PedagogicalCertificateRepository;
import com.example.final_web.DAO.UserRepository;
import com.example.final_web.dto.LecturerProfileDTO;
import com.example.final_web.dto.PedagogicalCertificateDTO;
import com.example.final_web.Entity.LecturerProfile;
import com.example.final_web.Entity.PedagogicalCertificate;
import com.example.final_web.Entity.User;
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

    private final LecturerProfileRepository profileRepository;
    private final PedagogicalCertificateRepository certRepository;
    private final UserRepository userRepository;

    public LecturerProfileServiceImpl(LecturerProfileRepository profileRepository,
                                     PedagogicalCertificateRepository certRepository,
                                     UserRepository userRepository) {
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
            throw new ResourceNotFoundException("ID người dùng không được để trống.");
        }
        LecturerProfile profile = profileRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy hồ sơ giảng viên cho User ID: " + userId));

        if (Boolean.TRUE.equals(profile.getIsDeleted())) {
            throw new ResourceNotFoundException("Hồ sơ giảng viên cho User ID " + userId + " đã bị xóa khỏi hệ thống.");
        }
        return LecturerProfile.toDTO(profile);
    }

    @Override
    public LecturerProfileDTO saveProfile(LecturerProfileDTO request) {
        if (request.getUserId() == null) {
            throw new ResourceNotFoundException("ID người dùng không được để trống.");
        }
        User user = userRepository.findById(request.getUserId())
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy người dùng với ID: " + request.getUserId()));

        if (Boolean.TRUE.equals(user.getIsDeleted())) {
            throw new ResourceNotFoundException("Người dùng với ID " + request.getUserId() + " đã bị xóa.");
        }

        LecturerProfile profile = profileRepository.findByUserId(request.getUserId())
                .orElse(null);

        if (profile == null) {
            profile = LecturerProfile.toEntity(request, user);
            profile.setIsDeleted(Boolean.FALSE);
        } else {
            profile.setAcademicTitle(request.getAcademicTitle());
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

        return LecturerProfile.toDTO(profileRepository.save(profile));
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
                throw new DuplicateResourceException("Hồ sơ chứng chỉ cho giảng viên '" + request.getLecturerName() + "' thuộc ngành '" + request.getMajor() + "' đã tồn tại.");
            }
        }

        User user = null;
        if (request.getUserId() != null) {
            user = userRepository.findById(request.getUserId())
                    .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy người dùng với ID: " + request.getUserId()));
            if (Boolean.TRUE.equals(user.getIsDeleted())) {
                throw new ResourceNotFoundException("Người dùng với ID " + request.getUserId() + " đã bị xóa.");
            }
        }
        PedagogicalCertificate cert = PedagogicalCertificate.toEntity(request, user);
        cert.setIsDeleted(Boolean.FALSE);
        return PedagogicalCertificate.toDTO(certRepository.save(cert));
    }

    @Override
    public PedagogicalCertificateDTO updateCertificate(Integer certId, PedagogicalCertificateDTO request) {
        if (certId == null) {
            throw new ResourceNotFoundException("ID chứng chỉ không được để trống.");
        }
        PedagogicalCertificate cert = certRepository.findById(certId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy chứng chỉ với ID: " + certId));

        if (Boolean.TRUE.equals(cert.getIsDeleted())) {
            throw new ResourceNotFoundException("Chứng chỉ với ID " + certId + " đã bị xóa, không thể cập nhật.");
        }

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

        return PedagogicalCertificate.toDTO(certRepository.save(cert));
    }

    @Override
    public void deleteCertificate(Integer certId) {
        if (certId == null) {
            throw new ResourceNotFoundException("ID chứng chỉ không được để trống.");
        }
        PedagogicalCertificate cert = certRepository.findById(certId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy chứng chỉ với ID: " + certId));

        if (Boolean.TRUE.equals(cert.getIsDeleted())) {
            throw new ResourceNotFoundException("Chứng chỉ với ID " + certId + " đã bị xóa trước đó.");
        }

        // Soft Delete (Xóa mềm)
        cert.setIsDeleted(Boolean.TRUE);
        certRepository.save(cert);
    }
}
