package com.example.final_web.dto;

import lombok.*;
import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PedagogicalCertificateDTO {
    private Integer certId;
    private Integer userId;
    private String lecturerName;
    private LocalDate birthDate;
    private String homeTown;
    private String gender;
    private String qualification;
    private String major;
    private Integer careerStartYear;
    private String pedagogicalCertStatus;
    private LocalDate pedagogicalCertDate;
    private String eduManagementCertStatus;
    private LocalDate eduManagementCertDate;
    private String basicItCertStatus;
    private LocalDate basicItCertDate;
    private String advancedItCertStatus;
    private LocalDate advancedItCertDate;

    public Integer getCertId() { return certId; }
    public void setCertId(Integer certId) { this.certId = certId; }

    public Integer getUserId() { return userId; }
    public void setUserId(Integer userId) { this.userId = userId; }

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
}
