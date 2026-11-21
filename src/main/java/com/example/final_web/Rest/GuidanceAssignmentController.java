package com.example.final_web.Rest;

import com.example.final_web.common.APIConstants;
import com.example.final_web.common.ApiResponse;
import com.example.final_web.common.MessageConstants;
import com.example.final_web.common.PageResponse;
import com.example.final_web.dto.GuidanceAssignmentRequestDTO;
import com.example.final_web.dto.GuidanceAssignmentResponseDTO;
import com.example.final_web.service.GuidanceAssignmentService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping(APIConstants.GUIDANCE_API)
@CrossOrigin(origins = "*")
public class GuidanceAssignmentController {

    private final GuidanceAssignmentService guidanceService;

    public GuidanceAssignmentController(GuidanceAssignmentService guidanceService) {
        this.guidanceService = guidanceService;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<PageResponse<GuidanceAssignmentResponseDTO>>> getGuidanceAssignments(
            @RequestParam(required = false) String guidanceType,
            @RequestParam(required = false) String academicYear,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = APIConstants.DEFAULT_PAGE_NUMBER) int page,
            @RequestParam(defaultValue = APIConstants.DEFAULT_PAGE_SIZE) int size) {
        PageResponse<GuidanceAssignmentResponseDTO> response = guidanceService.getGuidanceAssignments(guidanceType, academicYear, status, keyword, page, size);
        return ResponseEntity.ok(ApiResponse.ok(response));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<GuidanceAssignmentResponseDTO>> getGuidanceById(@PathVariable Integer id) {
        GuidanceAssignmentResponseDTO response = guidanceService.getGuidanceById(id);
        return ResponseEntity.ok(ApiResponse.ok(response));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<GuidanceAssignmentResponseDTO>> createGuidance(
            @Valid @RequestBody GuidanceAssignmentRequestDTO request) {
        GuidanceAssignmentResponseDTO response = guidanceService.createGuidance(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok(MessageConstants.MSG_CREATED, response));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<GuidanceAssignmentResponseDTO>> updateGuidance(
            @PathVariable Integer id,
            @Valid @RequestBody GuidanceAssignmentRequestDTO request) {
        GuidanceAssignmentResponseDTO response = guidanceService.updateGuidance(id, request);
        return ResponseEntity.ok(ApiResponse.ok(MessageConstants.MSG_UPDATED, response));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteGuidance(@PathVariable Integer id) {
        guidanceService.deleteGuidance(id);
        return ResponseEntity.ok(ApiResponse.ok(MessageConstants.MSG_DELETED, null));
    }
}
