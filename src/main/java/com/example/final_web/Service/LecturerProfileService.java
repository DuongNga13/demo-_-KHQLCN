package com.example.final_web.service;

import com.example.final_web.common.PageResponse;
import com.example.final_web.dto.LecturerProfileDTO;
import com.example.final_web.dto.PedagogicalCertificateDTO;

public interface LecturerProfileService {
    PageResponse<LecturerProfileDTO> getProfiles(String keyword, String title, int page, int size);
    LecturerProfileDTO getProfileByUserId(Integer userId);
    LecturerProfileDTO saveProfile(LecturerProfileDTO request);

    PageResponse<PedagogicalCertificateDTO> getCertificates(String keyword, String qualification, String major, int page, int size);
    PedagogicalCertificateDTO createCertificate(PedagogicalCertificateDTO request);
    PedagogicalCertificateDTO updateCertificate(Integer certId, PedagogicalCertificateDTO request);
    void deleteCertificate(Integer certId);
}
