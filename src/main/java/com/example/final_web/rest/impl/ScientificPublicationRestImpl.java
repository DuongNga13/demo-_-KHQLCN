package com.example.final_web.rest.impl;

import com.example.final_web.common.ApiResponse;
import com.example.final_web.common.MessageConstants;
import com.example.final_web.dto.PageResponse;
import com.example.final_web.dto.ScientificPublicationRequestDTO;
import com.example.final_web.dto.ScientificPublicationResponseDTO;
import com.example.final_web.rest.ScientificPublicationRest;
import com.example.final_web.service.ScientificPublicationService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
public class ScientificPublicationRestImpl implements ScientificPublicationRest {

    private final ScientificPublicationService publicationService;

    public ScientificPublicationRestImpl(ScientificPublicationService publicationService) {
        this.publicationService = publicationService;
    }

    @Override
    public ResponseEntity<ApiResponse<PageResponse<ScientificPublicationResponseDTO>>> getPublications(
            String keyword, String semesterYear, String type, String discipline, int page, int size) {
        PageResponse<ScientificPublicationResponseDTO> response = publicationService.getPublications(keyword, semesterYear, type, discipline, page, size);
        return ResponseEntity.ok(ApiResponse.ok(response));
    }

    @Override
    public ResponseEntity<ApiResponse<ScientificPublicationResponseDTO>> getPublicationById(Integer id) {
        ScientificPublicationResponseDTO response = publicationService.getPublicationById(id);
        return ResponseEntity.ok(ApiResponse.ok(response));
    }

    @Override
    public ResponseEntity<ApiResponse<ScientificPublicationResponseDTO>> createPublication(ScientificPublicationRequestDTO request) {
        ScientificPublicationResponseDTO response = publicationService.createPublication(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok(MessageConstants.MSG_CREATED, response));
    }

    @Override
    public ResponseEntity<ApiResponse<ScientificPublicationResponseDTO>> updatePublication(Integer id, ScientificPublicationRequestDTO request) {
        ScientificPublicationResponseDTO response = publicationService.updatePublication(id, request);
        return ResponseEntity.ok(ApiResponse.ok(MessageConstants.MSG_UPDATED, response));
    }

    @Override
    public ResponseEntity<ApiResponse<Void>> deletePublication(Integer id) {
        publicationService.deletePublication(id);
        return ResponseEntity.ok(ApiResponse.ok(MessageConstants.MSG_DELETED, null));
    }

    @Override
    public ResponseEntity<ApiResponse<ScientificPublicationResponseDTO>> approvePublication(Integer id) {
        ScientificPublicationResponseDTO response = publicationService.approvePublication(id);
        return ResponseEntity.ok(ApiResponse.ok(MessageConstants.MSG_UPDATED, response));
    }

    @Override
    public ResponseEntity<ApiResponse<ScientificPublicationResponseDTO>> requestSupplement(Integer id, Map<String, Object> body) {
        String note = body != null && body.get("note") != null ? String.valueOf(body.get("note")) : "";
        ScientificPublicationResponseDTO response = publicationService.requestSupplement(id, note);
        return ResponseEntity.ok(ApiResponse.ok(MessageConstants.MSG_UPDATED, response));
    }
}
