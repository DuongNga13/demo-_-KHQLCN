package com.example.final_web.Entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDate;
import com.example.final_web.dto.PedagogicalCertificateDTO;

@Entity
@Table(name = "pedagogical_certificates")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PedagogicalCertificate {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "cert_id")
    private Integer certId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private User user;

    @Column(name = "lecturer_name", nullable = false, length = 100)
    private String lecturerName;

    @Column(name = "birth_date")
    private LocalDate birthDate;

    @Column(name = "home_town", length = 100)
    private String homeTown; // Quê quán: Hà Nội, Hải Phòng

    @Column(name = "gender", length = 10)
    private String gender; // Nam, Nữ

    @Column(name = "qualification", length = 50)
    private String qualification; // Tiến sĩ, Thạc sĩ

    @Column(name = "major", length = 100)
    private String major; // Kỹ thuật môi trường, Khoa học vật liệu

    @Column(name = "career_start_year")
    private Integer careerStartYear; // Năm vào ngành: 2006

    @Column(name = "pedagogical_cert_status", length = 50)
    private String pedagogicalCertStatus; // Đã có, Chưa có

    @Column(name = "pedagogical_cert_date")
    private LocalDate pedagogicalCertDate;

    @Column(name = "edu_management_cert_status", length = 50)
    private String eduManagementCertStatus; // Đã có, Chưa có

    @Column(name = "edu_management_cert_date")
    private LocalDate eduManagementCertDate;

    @Column(name = "basic_it_cert_status", length = 50)
    private String basicItCertStatus; // Cơ bản, Đã có

    @Column(name = "basic_it_cert_date")
    private LocalDate basicItCertDate;

    @Column(name = "advanced_it_cert_status", length = 50)
    private String advancedItCertStatus; // Nâng cao, Đã có

    @Column(name = "advanced_it_cert_date")
    private LocalDate advancedItCertDate;

    @Column(name = "is_deleted", nullable = false)
    @Builder.Default
    private Boolean isDeleted = Boolean.FALSE;

    // Explicit Getters and Setters
    public Integer getCertId() { return certId; }
    public void setCertId(Integer certId) { this.certId = certId; }

    public Boolean getIsDeleted() { return isDeleted; }
    public void setIsDeleted(Boolean isDeleted) { this.isDeleted = isDeleted; }

    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }

    public String getLecturerName() { return lecturerName; }
    public void setLecturerName(String lecturerName) { this.lecturerName = lecturerName; }

    public LocalDate getBirthDate() { return birthDate; }
    public void setBirthDate(LocalDate birthDate) { this.birthDate = birthDate; }

    public String getHomeTown() { return homeTown; }
    public void setHomeTown(String homeTown) { this.homeTown = homeTown; }

    public String getGender() { return gender; }
    public void setGender(String gender) { this.gender = gender; }

    public String getQualification() { return qualification; }
    public void setQualification(String qualification) { this.qualification = qualification; }

    public String getMajor() { return major; }
    public void setMajor(String major) { this.major = major; }

    public Integer getCareerStartYear() { return careerStartYear; }
    public void setCareerStartYear(Integer careerStartYear) { this.careerStartYear = careerStartYear; }

    public String getPedagogicalCertStatus() { return pedagogicalCertStatus; }
    public void setPedagogicalCertStatus(String pedagogicalCertStatus) { this.pedagogicalCertStatus = pedagogicalCertStatus; }

    public LocalDate getPedagogicalCertDate() { return pedagogicalCertDate; }
    public void setPedagogicalCertDate(LocalDate pedagogicalCertDate) { this.pedagogicalCertDate = pedagogicalCertDate; }

    public String getEduManagementCertStatus() { return eduManagementCertStatus; }
    public void setEduManagementCertStatus(String eduManagementCertStatus) { this.eduManagementCertStatus = eduManagementCertStatus; }

    public LocalDate getEduManagementCertDate() { return eduManagementCertDate; }
    public void setEduManagementCertDate(LocalDate eduManagementCertDate) { this.eduManagementCertDate = eduManagementCertDate; }

    public String getBasicItCertStatus() { return basicItCertStatus; }
    public void setBasicItCertStatus(String basicItCertStatus) { this.basicItCertStatus = basicItCertStatus; }

    public LocalDate getBasicItCertDate() { return basicItCertDate; }
    public void setBasicItCertDate(LocalDate basicItCertDate) { this.basicItCertDate = basicItCertDate; }

    public String getAdvancedItCertStatus() { return advancedItCertStatus; }
    public void setAdvancedItCertStatus(String advancedItCertStatus) { this.advancedItCertStatus = advancedItCertStatus; }

    public LocalDate getAdvancedItCertDate() { return advancedItCertDate; }
    public void setAdvancedItCertDate(LocalDate advancedItCertDate) { this.advancedItCertDate = advancedItCertDate; }

    // ==================== MAPPER METHODS ====================
    public static PedagogicalCertificate toEntity(PedagogicalCertificateDTO dto, User user) {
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

    public static PedagogicalCertificateDTO toDTO(PedagogicalCertificate entity) {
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

    public static void updateEntity(PedagogicalCertificate entity, PedagogicalCertificateDTO dto, User user) {
        if (entity == null || dto == null) return;
        if (user != null) entity.setUser(user);
        if (dto.getLecturerName() != null) entity.setLecturerName(dto.getLecturerName());
        if (dto.getBirthDate() != null) entity.setBirthDate(dto.getBirthDate());
        if (dto.getHomeTown() != null) entity.setHomeTown(dto.getHomeTown());
        if (dto.getGender() != null) entity.setGender(dto.getGender());
        if (dto.getQualification() != null) entity.setQualification(dto.getQualification());
        if (dto.getMajor() != null) entity.setMajor(dto.getMajor());
        if (dto.getCareerStartYear() != null) entity.setCareerStartYear(dto.getCareerStartYear());
        if (dto.getPedagogicalCertStatus() != null) entity.setPedagogicalCertStatus(dto.getPedagogicalCertStatus());
        if (dto.getPedagogicalCertDate() != null) entity.setPedagogicalCertDate(dto.getPedagogicalCertDate());
        if (dto.getEduManagementCertStatus() != null) entity.setEduManagementCertStatus(dto.getEduManagementCertStatus());
        if (dto.getEduManagementCertDate() != null) entity.setEduManagementCertDate(dto.getEduManagementCertDate());
        if (dto.getBasicItCertStatus() != null) entity.setBasicItCertStatus(dto.getBasicItCertStatus());
        if (dto.getBasicItCertDate() != null) entity.setBasicItCertDate(dto.getBasicItCertDate());
        if (dto.getAdvancedItCertStatus() != null) entity.setAdvancedItCertStatus(dto.getAdvancedItCertStatus());
        if (dto.getAdvancedItCertDate() != null) entity.setAdvancedItCertDate(dto.getAdvancedItCertDate());
    }
}
