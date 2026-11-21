package com.example.final_web.dto;

import lombok.*;
import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LecturerProfileDTO {
    private Integer profileId;
    private Integer userId;
    private String fullName;
    private String academicTitle;
    private String englishCertificate;
    private LocalDate englishCertDate;
    private String itCertificate;
    private LocalDate itCertDate;
    private Integer mainAuthorBookCount;
    private Integer coAuthorBookCount;
    private Integer phdGuidanceCount;
    private Integer bscGuidanceCount;
    private Integer leadProjectCount;
    private Integer joinProjectCount;
    private String lecturerRank;
    private String passportFullName;
    private String passportType;
    private String passportReturnPlace;
    private LocalDate passportDate;

    public Integer getProfileId() { return profileId; }
    public void setProfileId(Integer profileId) { this.profileId = profileId; }

    public Integer getUserId() { return userId; }
    public void setUserId(Integer userId) { this.userId = userId; }

    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }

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
}
