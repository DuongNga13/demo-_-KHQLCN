package com.example.final_web.service;

import com.example.final_web.common.PageResponse;
import com.example.final_web.dto.DoctoralCandidateDTO;

public interface DoctoralCandidateService {
    PageResponse<DoctoralCandidateDTO> getCandidates(String keyword, String cohort, String status, String dept, int page, int size);
    DoctoralCandidateDTO getCandidateById(Integer candidateId);
    DoctoralCandidateDTO createCandidate(DoctoralCandidateDTO request);
    DoctoralCandidateDTO updateCandidate(Integer candidateId, DoctoralCandidateDTO request);
    void deleteCandidate(Integer candidateId);
}
