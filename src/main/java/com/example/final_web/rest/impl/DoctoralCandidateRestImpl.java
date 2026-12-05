package com.example.final_web.rest.impl;

import com.example.final_web.common.ApiResponse;
import com.example.final_web.common.MessageConstants;
import com.example.final_web.dto.DoctoralCandidateDTO;
import com.example.final_web.dto.PageResponse;
import com.example.final_web.rest.DoctoralCandidateRest;
import com.example.final_web.service.DoctoralCandidateService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
public class DoctoralCandidateRestImpl implements DoctoralCandidateRest {

    private final DoctoralCandidateService candidateService;

    public DoctoralCandidateRestImpl(DoctoralCandidateService candidateService) {
        this.candidateService = candidateService;
    }

    @Override
    public ResponseEntity<ApiResponse<PageResponse<DoctoralCandidateDTO>>> getCandidates(
            String keyword, String cohort, String status, String dept, int page, int size) {
        PageResponse<DoctoralCandidateDTO> response = candidateService.getCandidates(keyword, cohort, status, dept, page, size);
        return ResponseEntity.ok(ApiResponse.ok(response));
    }

    @Override
    public ResponseEntity<ApiResponse<DoctoralCandidateDTO>> getCandidateById(Integer id) {
        DoctoralCandidateDTO response = candidateService.getCandidateById(id);
        return ResponseEntity.ok(ApiResponse.ok(response));
    }

    @Override
    public ResponseEntity<ApiResponse<DoctoralCandidateDTO>> createCandidate(DoctoralCandidateDTO request) {
        DoctoralCandidateDTO response = candidateService.createCandidate(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok(MessageConstants.MSG_CREATED, response));
    }

    @Override
    public ResponseEntity<ApiResponse<DoctoralCandidateDTO>> updateCandidate(Integer id, DoctoralCandidateDTO request) {
        DoctoralCandidateDTO response = candidateService.updateCandidate(id, request);
        return ResponseEntity.ok(ApiResponse.ok(MessageConstants.MSG_UPDATED, response));
    }

    @Override
    public ResponseEntity<ApiResponse<Void>> deleteCandidate(Integer id) {
        candidateService.deleteCandidate(id);
        return ResponseEntity.ok(ApiResponse.ok(MessageConstants.MSG_DELETED, null));
    }

    @Override
    public ResponseEntity<ApiResponse<DoctoralCandidateDTO>> approveCandidate(Integer id) {
        DoctoralCandidateDTO response = candidateService.approveCandidate(id);
        return ResponseEntity.ok(ApiResponse.ok(MessageConstants.MSG_UPDATED, response));
    }

    @Override
    public ResponseEntity<ApiResponse<DoctoralCandidateDTO>> requestSupplement(Integer id, Map<String, Object> body) {
        String note = body != null && body.get("note") != null ? String.valueOf(body.get("note")) : "";
        DoctoralCandidateDTO response = candidateService.requestSupplement(id, note);
        return ResponseEntity.ok(ApiResponse.ok(MessageConstants.MSG_UPDATED, response));
    }
}
