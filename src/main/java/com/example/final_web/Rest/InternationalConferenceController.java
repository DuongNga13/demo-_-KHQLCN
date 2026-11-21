package com.example.final_web.Rest;

import com.example.final_web.common.APIConstants;
import com.example.final_web.common.ApiResponse;
import com.example.final_web.common.MessageConstants;
import com.example.final_web.common.PageResponse;
import com.example.final_web.dto.InternationalConferenceRequestDTO;
import com.example.final_web.dto.InternationalConferenceResponseDTO;
import com.example.final_web.service.InternationalConferenceService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping(APIConstants.CONFERENCES_API)
@CrossOrigin(origins = "*")
public class InternationalConferenceController {

    private final InternationalConferenceService conferenceService;

    public InternationalConferenceController(InternationalConferenceService conferenceService) {
        this.conferenceService = conferenceService;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<PageResponse<InternationalConferenceResponseDTO>>> getConferences(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String academicYear,
            @RequestParam(required = false) String field,
            @RequestParam(required = false) String resolutionStatus,
            @RequestParam(defaultValue = APIConstants.DEFAULT_PAGE_NUMBER) int page,
            @RequestParam(defaultValue = APIConstants.DEFAULT_PAGE_SIZE) int size) {
        PageResponse<InternationalConferenceResponseDTO> response = conferenceService.getConferences(keyword, academicYear, field, resolutionStatus, page, size);
        return ResponseEntity.ok(ApiResponse.ok(response));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<InternationalConferenceResponseDTO>> getConferenceById(@PathVariable Integer id) {
        InternationalConferenceResponseDTO response = conferenceService.getConferenceById(id);
        return ResponseEntity.ok(ApiResponse.ok(response));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<InternationalConferenceResponseDTO>> createConference(
            @Valid @RequestBody InternationalConferenceRequestDTO request) {
        InternationalConferenceResponseDTO response = conferenceService.createConference(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok(MessageConstants.MSG_CREATED, response));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<InternationalConferenceResponseDTO>> updateConference(
            @PathVariable Integer id,
            @Valid @RequestBody InternationalConferenceRequestDTO request) {
        InternationalConferenceResponseDTO response = conferenceService.updateConference(id, request);
        return ResponseEntity.ok(ApiResponse.ok(MessageConstants.MSG_UPDATED, response));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteConference(@PathVariable Integer id) {
        conferenceService.deleteConference(id);
        return ResponseEntity.ok(ApiResponse.ok(MessageConstants.MSG_DELETED, null));
    }
}
