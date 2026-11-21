package com.example.final_web.Rest;

import com.example.final_web.common.APIConstants;
import com.example.final_web.common.ApiResponse;
import com.example.final_web.common.MessageConstants;
import com.example.final_web.common.PageResponse;
import com.example.final_web.dto.ScientificPublicationRequestDTO;
import com.example.final_web.dto.ScientificPublicationResponseDTO;
import com.example.final_web.service.ScientificPublicationService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping(APIConstants.PUBLICATIONS_API)
@CrossOrigin(origins = "*")
public class ScientificPublicationController {

    private final ScientificPublicationService publicationService;

    public ScientificPublicationController(ScientificPublicationService publicationService) {
        this.publicationService = publicationService;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<PageResponse<ScientificPublicationResponseDTO>>> getPublications(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String semesterYear,
            @RequestParam(required = false) String type,
            @RequestParam(required = false) String discipline,
            @RequestParam(defaultValue = APIConstants.DEFAULT_PAGE_NUMBER) int page,
            @RequestParam(defaultValue = APIConstants.DEFAULT_PAGE_SIZE) int size) {
        PageResponse<ScientificPublicationResponseDTO> response = publicationService.getPublications(keyword, semesterYear, type, discipline, page, size);
        return ResponseEntity.ok(ApiResponse.ok(response));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<ScientificPublicationResponseDTO>> getPublicationById(@PathVariable Integer id) {
        ScientificPublicationResponseDTO response = publicationService.getPublicationById(id);
        return ResponseEntity.ok(ApiResponse.ok(response));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<ScientificPublicationResponseDTO>> createPublication(
            @Valid @RequestBody ScientificPublicationRequestDTO request) {
        ScientificPublicationResponseDTO response = publicationService.createPublication(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok(MessageConstants.MSG_CREATED, response));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<ScientificPublicationResponseDTO>> updatePublication(
            @PathVariable Integer id,
            @Valid @RequestBody ScientificPublicationRequestDTO request) {
        ScientificPublicationResponseDTO response = publicationService.updatePublication(id, request);
        return ResponseEntity.ok(ApiResponse.ok(MessageConstants.MSG_UPDATED, response));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deletePublication(@PathVariable Integer id) {
        publicationService.deletePublication(id);
        return ResponseEntity.ok(ApiResponse.ok(MessageConstants.MSG_DELETED, null));
    }
}
