package com.example.final_web.service;

import com.example.final_web.dto.PageResponse;
import com.example.final_web.dto.ScientificPublicationRequestDTO;
import com.example.final_web.dto.ScientificPublicationResponseDTO;

public interface ScientificPublicationService {
    PageResponse<ScientificPublicationResponseDTO> getPublications(String keyword, String semesterYear, String type, String discipline, int page, int size);
    ScientificPublicationResponseDTO getPublicationById(Integer publicationId);
    ScientificPublicationResponseDTO createPublication(ScientificPublicationRequestDTO request);
    ScientificPublicationResponseDTO updatePublication(Integer publicationId, ScientificPublicationRequestDTO request);
    ScientificPublicationResponseDTO approvePublication(Integer publicationId);
    ScientificPublicationResponseDTO requestSupplement(Integer publicationId, String note);
    void deletePublication(Integer publicationId);
}
