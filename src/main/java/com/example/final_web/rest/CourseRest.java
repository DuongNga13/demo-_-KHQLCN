package com.example.final_web.rest;

import com.example.final_web.common.APIConstants;
import com.example.final_web.common.ApiResponse;
import com.example.final_web.dto.CourseRequestDTO;
import com.example.final_web.dto.CourseResponseDTO;
import com.example.final_web.dto.PageResponse;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RequestMapping(APIConstants.COURSES_API)
public interface CourseRest {

    @GetMapping
    ResponseEntity<ApiResponse<PageResponse<CourseResponseDTO>>> getCourses(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String level,
            @RequestParam(required = false) String academicYear,
            @RequestParam(defaultValue = APIConstants.DEFAULT_PAGE_NUMBER) int page,
            @RequestParam(defaultValue = APIConstants.DEFAULT_PAGE_SIZE) int size);

    @GetMapping("/counts")
    ResponseEntity<ApiResponse<Map<String, Long>>> getCourseCounts();

    @GetMapping("/{code}")
    ResponseEntity<ApiResponse<CourseResponseDTO>> getCourseByCode(@PathVariable String code);

    @PostMapping
    ResponseEntity<ApiResponse<CourseResponseDTO>> createCourse(@Valid @RequestBody CourseRequestDTO request);

    @PutMapping("/{code}")
    ResponseEntity<ApiResponse<CourseResponseDTO>> updateCourse(
            @PathVariable String code,
            @Valid @RequestBody CourseRequestDTO request);

    @DeleteMapping("/{code}")
    ResponseEntity<ApiResponse<Void>> deleteCourse(@PathVariable String code);
}
