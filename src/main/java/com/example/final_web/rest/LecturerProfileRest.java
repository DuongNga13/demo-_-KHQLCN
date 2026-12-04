package com.example.final_web.rest;

import com.example.final_web.common.APIConstants;
import com.example.final_web.common.ApiResponse;
import com.example.final_web.dto.LecturerProfileDTO;
import com.example.final_web.dto.PageResponse;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RequestMapping(APIConstants.LECTURERS_API)
public interface LecturerProfileRest {

    @GetMapping("/profiles")
    ResponseEntity<ApiResponse<PageResponse<LecturerProfileDTO>>> getProfiles(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String title,
            @RequestParam(defaultValue = APIConstants.DEFAULT_PAGE_NUMBER) int page,
            @RequestParam(defaultValue = APIConstants.DEFAULT_PAGE_SIZE) int size);

    @GetMapping("/profiles/{userId}")
    ResponseEntity<ApiResponse<LecturerProfileDTO>> getProfileByUserId(@PathVariable Integer userId);

    @PostMapping("/profiles")
    ResponseEntity<ApiResponse<LecturerProfileDTO>> saveProfile(@Valid @RequestBody LecturerProfileDTO request);
}
