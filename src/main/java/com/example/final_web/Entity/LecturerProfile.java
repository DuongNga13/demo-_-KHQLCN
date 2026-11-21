package com.example.final_web.Entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDate;
import com.example.final_web.dto.LecturerProfileDTO;
import com.example.final_web.dto.PedagogicalCertificateDTO;

@Entity
@Table(name = "lecturer_profiles")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LecturerProfile {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "profile_id")
    private Integer profileId;

    @OneToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "user_id", nullable = false, unique = true)
    private User user;

    @Column(name = "academic_title", length = 50)
    private String academicTitle; // Phó giáo sư, Giáo sư, Tiến sĩ

    @Column(name = "english_certificate", length = 100)
    private String englishCertificate; // IELTS 7.5

    @Column(name = "english_cert_date")
    private LocalDate englishCertDate; // Cấp ngày 15/04/2025

    @Column(name = "it_certificate", length = 100)
    private String itCertificate; // Ứng dụng công nghệ thông tin nâng cao

    @Column(name = "it_cert_date")
    private LocalDate itCertDate; // Cấp ngày 20/06/2024

    @Column(name = "main_author_book_count")
    private Integer mainAuthorBookCount; // Sách chủ biên

    @Column(name = "co_author_book_count")
    private Integer coAuthorBookCount; // Sách tham gia

    @Column(name = "phd_guidance_count")
    private Integer phdGuidanceCount; // Hướng dẫn nghiên cứu sinh

    @Column(name = "bsc_guidance_count")
    private Integer bscGuidanceCount; // Hướng dẫn đại học

    @Column(name = "lead_project_count")
    private Integer leadProjectCount; // Đề tài chủ trì

    @Column(name = "join_project_count")
    private Integer joinProjectCount; // Đề tài tham gia

    @Column(name = "lecturer_rank", length = 50)
    private String lecturerRank; // Giảng viên, Giảng viên chính, Giảng viên cao cấp

    @Column(name = "passport_full_name", length = 100)
    private String passportFullName;

    @Column(name = "passport_type", length = 50)
    private String passportType; // Hộ chiếu phổ thông

    @Column(name = "passport_return_place", length = 150)
    private String passportReturnPlace; // Phòng Hành chính tổng hợp

    @Column(name = "passport_date")
    private LocalDate passportDate;

    @Column(name = "is_deleted", nullable = false)
    @Builder.Default
    private Boolean isDeleted = Boolean.FALSE;

    // Explicit Getters and Setters
    public Integer getProfileId() { return profileId; }
    public void setProfileId(Integer profileId) { this.profileId = profileId; }

    public Boolean getIsDeleted() { return isDeleted; }
    public void setIsDeleted(Boolean isDeleted) { this.isDeleted = isDeleted; }

    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }

    public String getAcademicTitle() { return academicTitle; }
    public void setAcademicTitle(String academicTitle) { this.academicTitle = academicTitle; }

    public String getEnglishCertificate() { return englishCertificate; }
    public void setEnglishCertificate(String englishCertificate) { this.englishCertificate = englishCertificate; }

    public LocalDate getEnglishCertDate() { return englishCertDate; }
    public void setEnglishCertDate(LocalDate englishCertDate) { this.englishCertDate = englishCertDate; }

    public String getItCertificate() { return itCertificate; }
    public void setItCertificate(String itCertificate) { this.itCertificate = itCertificate; }

    public LocalDate getItCertDate() { return itCertDate; }
    public void setItCertDate(LocalDate itCertDate) { this.itCertDate = itCertDate; }

    public Integer getMainAuthorBookCount() { return mainAuthorBookCount; }
    public void setMainAuthorBookCount(Integer mainAuthorBookCount) { this.mainAuthorBookCount = mainAuthorBookCount; }

    public Integer getCoAuthorBookCount() { return coAuthorBookCount; }
    public void setCoAuthorBookCount(Integer coAuthorBookCount) { this.coAuthorBookCount = coAuthorBookCount; }

    public Integer getPhdGuidanceCount() { return phdGuidanceCount; }
    public void setPhdGuidanceCount(Integer phdGuidanceCount) { this.phdGuidanceCount = phdGuidanceCount; }

    public Integer getBscGuidanceCount() { return bscGuidanceCount; }
    public void setBscGuidanceCount(Integer bscGuidanceCount) { this.bscGuidanceCount = bscGuidanceCount; }

    public Integer getLeadProjectCount() { return leadProjectCount; }
    public void setLeadProjectCount(Integer leadProjectCount) { this.leadProjectCount = leadProjectCount; }

    public Integer getJoinProjectCount() { return joinProjectCount; }
    public void setJoinProjectCount(Integer joinProjectCount) { this.joinProjectCount = joinProjectCount; }

    public String getLecturerRank() { return lecturerRank; }
    public void setLecturerRank(String lecturerRank) { this.lecturerRank = lecturerRank; }

    public String getPassportFullName() { return passportFullName; }
    public void setPassportFullName(String passportFullName) { this.passportFullName = passportFullName; }

    public String getPassportType() { return passportType; }
    public void setPassportType(String passportType) { this.passportType = passportType; }

    public String getPassportReturnPlace() { return passportReturnPlace; }
    public void setPassportReturnPlace(String passportReturnPlace) { this.passportReturnPlace = passportReturnPlace; }

    public LocalDate getPassportDate() { return passportDate; }
    public void setPassportDate(LocalDate passportDate) { this.passportDate = passportDate; }

    //mapper
    // ==================== MAPPER METHODS ====================
    public static LecturerProfile toEntity(LecturerProfileDTO dto, User user) {
        if (dto == null) return null;
        LecturerProfile profile = new LecturerProfile();
        profile.setUser(user);
        profile.setAcademicTitle(dto.getAcademicTitle());
        profile.setEnglishCertificate(dto.getEnglishCertificate());
        profile.setEnglishCertDate(dto.getEnglishCertDate());
        profile.setItCertificate(dto.getItCertificate());
        profile.setItCertDate(dto.getItCertDate());
        profile.setMainAuthorBookCount(dto.getMainAuthorBookCount() != null ? dto.getMainAuthorBookCount() : 0);
        profile.setCoAuthorBookCount(dto.getCoAuthorBookCount() != null ? dto.getCoAuthorBookCount() : 0);
        profile.setPhdGuidanceCount(dto.getPhdGuidanceCount() != null ? dto.getPhdGuidanceCount() : 0);
        profile.setBscGuidanceCount(dto.getBscGuidanceCount() != null ? dto.getBscGuidanceCount() : 0);
        profile.setLeadProjectCount(dto.getLeadProjectCount() != null ? dto.getLeadProjectCount() : 0);
        profile.setJoinProjectCount(dto.getJoinProjectCount() != null ? dto.getJoinProjectCount() : 0);
        profile.setLecturerRank(dto.getLecturerRank());
        profile.setPassportFullName(dto.getPassportFullName());
        profile.setPassportType(dto.getPassportType());
        profile.setPassportReturnPlace(dto.getPassportReturnPlace());
        profile.setPassportDate(dto.getPassportDate());
        return profile;
    }

    public static LecturerProfileDTO toDTO(LecturerProfile entity) {
        if (entity == null) return null;
        LecturerProfileDTO dto = new LecturerProfileDTO();
        dto.setProfileId(entity.getProfileId());
        if (entity.getUser() != null) {
            dto.setUserId(entity.getUser().getUserId());
            dto.setFullName(entity.getUser().getFullName());
        }
        dto.setAcademicTitle(entity.getAcademicTitle());
        dto.setEnglishCertificate(entity.getEnglishCertificate());
        dto.setEnglishCertDate(entity.getEnglishCertDate());
        dto.setItCertificate(entity.getItCertificate());
        dto.setItCertDate(entity.getItCertDate());
        dto.setMainAuthorBookCount(entity.getMainAuthorBookCount());
        dto.setCoAuthorBookCount(entity.getCoAuthorBookCount());
        dto.setPhdGuidanceCount(entity.getPhdGuidanceCount());
        dto.setBscGuidanceCount(entity.getBscGuidanceCount());
        dto.setLeadProjectCount(entity.getLeadProjectCount());
        dto.setJoinProjectCount(entity.getJoinProjectCount());
        dto.setLecturerRank(entity.getLecturerRank());
        dto.setPassportFullName(entity.getPassportFullName());
        dto.setPassportType(entity.getPassportType());
        dto.setPassportReturnPlace(entity.getPassportReturnPlace());
        dto.setPassportDate(entity.getPassportDate());
        return dto;
    }

    public static void updateEntity(LecturerProfile entity, LecturerProfileDTO dto, User user) {
        if (entity == null || dto == null) return;
        if (user != null) entity.setUser(user);
        if (dto.getAcademicTitle() != null) entity.setAcademicTitle(dto.getAcademicTitle());
        if (dto.getEnglishCertificate() != null) entity.setEnglishCertificate(dto.getEnglishCertificate());
        if (dto.getEnglishCertDate() != null) entity.setEnglishCertDate(dto.getEnglishCertDate());
        if (dto.getItCertificate() != null) entity.setItCertificate(dto.getItCertificate());
        if (dto.getItCertDate() != null) entity.setItCertDate(dto.getItCertDate());
        if (dto.getMainAuthorBookCount() != null) entity.setMainAuthorBookCount(dto.getMainAuthorBookCount());
        if (dto.getCoAuthorBookCount() != null) entity.setCoAuthorBookCount(dto.getCoAuthorBookCount());
        if (dto.getPhdGuidanceCount() != null) entity.setPhdGuidanceCount(dto.getPhdGuidanceCount());
        if (dto.getBscGuidanceCount() != null) entity.setBscGuidanceCount(dto.getBscGuidanceCount());
        if (dto.getLeadProjectCount() != null) entity.setLeadProjectCount(dto.getLeadProjectCount());
        if (dto.getJoinProjectCount() != null) entity.setJoinProjectCount(dto.getJoinProjectCount());
        if (dto.getLecturerRank() != null) entity.setLecturerRank(dto.getLecturerRank());
        if (dto.getPassportFullName() != null) entity.setPassportFullName(dto.getPassportFullName());
        if (dto.getPassportType() != null) entity.setPassportType(dto.getPassportType());
        if (dto.getPassportReturnPlace() != null) entity.setPassportReturnPlace(dto.getPassportReturnPlace());
        if (dto.getPassportDate() != null) entity.setPassportDate(dto.getPassportDate());
    }

    public static PedagogicalCertificate toPedagogicalCertEntity(PedagogicalCertificateDTO dto, User user) {
        if (dto == null) return null;
        PedagogicalCertificate cert = new PedagogicalCertificate();
        cert.setUser(user);
        cert.setLecturerName(dto.getLecturerName());
        cert.setBirthDate(dto.getBirthDate());
        cert.setHomeTown(dto.getHomeTown());
        cert.setGender(dto.getGender());
        cert.setQualification(dto.getQualification());
        cert.setMajor(dto.getMajor());
        cert.setCareerStartYear(dto.getCareerStartYear());
        cert.setPedagogicalCertStatus(dto.getPedagogicalCertStatus());
        cert.setPedagogicalCertDate(dto.getPedagogicalCertDate());
        cert.setEduManagementCertStatus(dto.getEduManagementCertStatus());
        cert.setEduManagementCertDate(dto.getEduManagementCertDate());
        cert.setBasicItCertStatus(dto.getBasicItCertStatus());
        cert.setBasicItCertDate(dto.getBasicItCertDate());
        cert.setAdvancedItCertStatus(dto.getAdvancedItCertStatus());
        cert.setAdvancedItCertDate(dto.getAdvancedItCertDate());
        return cert;
    }

    public static PedagogicalCertificateDTO toPedagogicalCertDTO(PedagogicalCertificate entity) {
        if (entity == null) return null;
        PedagogicalCertificateDTO dto = new PedagogicalCertificateDTO();
        dto.setCertId(entity.getCertId());
        if (entity.getUser() != null) {
            dto.setUserId(entity.getUser().getUserId());
        }
        dto.setLecturerName(entity.getLecturerName());
        dto.setBirthDate(entity.getBirthDate());
        dto.setHomeTown(entity.getHomeTown());
        dto.setGender(entity.getGender());
        dto.setQualification(entity.getQualification());
        dto.setMajor(entity.getMajor());
        dto.setCareerStartYear(entity.getCareerStartYear());
        dto.setPedagogicalCertStatus(entity.getPedagogicalCertStatus());
        dto.setPedagogicalCertDate(entity.getPedagogicalCertDate());
        dto.setEduManagementCertStatus(entity.getEduManagementCertStatus());
        dto.setEduManagementCertDate(entity.getEduManagementCertDate());
        dto.setBasicItCertStatus(entity.getBasicItCertStatus());
        dto.setBasicItCertDate(entity.getBasicItCertDate());
        dto.setAdvancedItCertStatus(entity.getAdvancedItCertStatus());
        dto.setAdvancedItCertDate(entity.getAdvancedItCertDate());
        return dto;
    }
}
