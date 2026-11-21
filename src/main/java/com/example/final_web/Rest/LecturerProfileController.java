package com.example.final_web.Rest;

import com.example.final_web.common.APIConstants;
import com.example.final_web.common.ApiResponse;
import com.example.final_web.common.MessageConstants;
import com.example.final_web.common.PageResponse;
import com.example.final_web.dto.LecturerProfileDTO;
import com.example.final_web.dto.PedagogicalCertificateDTO;
import com.example.final_web.service.LecturerProfileService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping(APIConstants.LECTURERS_API)
@CrossOrigin(origins = "*")
public class LecturerProfileController {

    private final LecturerProfileService profileService;

    public LecturerProfileController(LecturerProfileService profileService) {
        this.profileService = profileService;
    }

    @GetMapping("/profiles")
    public ResponseEntity<ApiResponse<PageResponse<LecturerProfileDTO>>> getProfiles(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String title,
            @RequestParam(defaultValue = APIConstants.DEFAULT_PAGE_NUMBER) int page,
            @RequestParam(defaultValue = APIConstants.DEFAULT_PAGE_SIZE) int size) {
        PageResponse<LecturerProfileDTO> response = profileService.getProfiles(keyword, title, page, size);
        return ResponseEntity.ok(ApiResponse.ok(response));
    }

    @GetMapping("/profiles/{userId}")
    public ResponseEntity<ApiResponse<LecturerProfileDTO>> getProfileByUserId(@PathVariable Integer userId) {
        LecturerProfileDTO response = profileService.getProfileByUserId(userId);
        return ResponseEntity.ok(ApiResponse.ok(response));
    }

    @PostMapping("/profiles")
    public ResponseEntity<ApiResponse<LecturerProfileDTO>> saveProfile(@Valid @RequestBody LecturerProfileDTO request) {
        LecturerProfileDTO response = profileService.saveProfile(request);
        return ResponseEntity.ok(ApiResponse.ok(MessageConstants.MSG_UPDATED, response));
    }

    @GetMapping("/certificates")
    public ResponseEntity<ApiResponse<PageResponse<PedagogicalCertificateDTO>>> getCertificates(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String qualification,
            @RequestParam(required = false) String major,
            @RequestParam(defaultValue = APIConstants.DEFAULT_PAGE_NUMBER) int page,
            @RequestParam(defaultValue = APIConstants.DEFAULT_PAGE_SIZE) int size) {
        PageResponse<PedagogicalCertificateDTO> response = profileService.getCertificates(keyword, qualification, major, page, size);
        return ResponseEntity.ok(ApiResponse.ok(response));
    }

    @PostMapping("/certificates")
    public ResponseEntity<ApiResponse<PedagogicalCertificateDTO>> createCertificate(
            @Valid @RequestBody PedagogicalCertificateDTO request) {
        PedagogicalCertificateDTO response = profileService.createCertificate(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok(MessageConstants.MSG_CREATED, response));
    }

    @PutMapping("/certificates/{id}")
    public ResponseEntity<ApiResponse<PedagogicalCertificateDTO>> updateCertificate(
            @PathVariable Integer id,
            @Valid @RequestBody PedagogicalCertificateDTO request) {
        PedagogicalCertificateDTO response = profileService.updateCertificate(id, request);
        return ResponseEntity.ok(ApiResponse.ok(MessageConstants.MSG_UPDATED, response));
    }

    @DeleteMapping("/certificates/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteCertificate(@PathVariable Integer id) {
        profileService.deleteCertificate(id);
        return ResponseEntity.ok(ApiResponse.ok(MessageConstants.MSG_DELETED, null));
    }
}
