package com.example.final_web.Rest;

import com.example.final_web.common.APIConstants;
import com.example.final_web.common.ApiResponse;
import com.example.final_web.common.MessageConstants;
import com.example.final_web.common.PageResponse;
import com.example.final_web.dto.DoctoralCandidateDTO;
import com.example.final_web.service.DoctoralCandidateService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping(APIConstants.CANDIDATES_API)
@CrossOrigin(origins = "*")
public class DoctoralCandidateController {

    private final DoctoralCandidateService candidateService;

    public DoctoralCandidateController(DoctoralCandidateService candidateService) {
        this.candidateService = candidateService;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<PageResponse<DoctoralCandidateDTO>>> getCandidates(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String cohort,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String dept,
            @RequestParam(defaultValue = APIConstants.DEFAULT_PAGE_NUMBER) int page,
            @RequestParam(defaultValue = APIConstants.DEFAULT_PAGE_SIZE) int size) {
        PageResponse<DoctoralCandidateDTO> response = candidateService.getCandidates(keyword, cohort, status, dept, page, size);
        return ResponseEntity.ok(ApiResponse.ok(response));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<DoctoralCandidateDTO>> getCandidateById(@PathVariable Integer id) {
        DoctoralCandidateDTO response = candidateService.getCandidateById(id);
        return ResponseEntity.ok(ApiResponse.ok(response));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<DoctoralCandidateDTO>> createCandidate(@Valid @RequestBody DoctoralCandidateDTO request) {
        DoctoralCandidateDTO response = candidateService.createCandidate(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok(MessageConstants.MSG_CREATED, response));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<DoctoralCandidateDTO>> updateCandidate(
            @PathVariable Integer id,
            @Valid @RequestBody DoctoralCandidateDTO request) {
        DoctoralCandidateDTO response = candidateService.updateCandidate(id, request);
        return ResponseEntity.ok(ApiResponse.ok(MessageConstants.MSG_UPDATED, response));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteCandidate(@PathVariable Integer id) {
        candidateService.deleteCandidate(id);
        return ResponseEntity.ok(ApiResponse.ok(MessageConstants.MSG_DELETED, null));
    }
}
