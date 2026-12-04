package com.example.final_web.rest.impl;

import com.example.final_web.common.ApiResponse;
import com.example.final_web.common.MessageConstants;
import com.example.final_web.dto.CourseRequestDTO;
import com.example.final_web.dto.CourseResponseDTO;
import com.example.final_web.dto.PageResponse;
import com.example.final_web.rest.CourseRest;
import com.example.final_web.service.CourseService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
public class CourseRestImpl implements CourseRest {

    private final CourseService courseService;

    public CourseRestImpl(CourseService courseService) {
        this.courseService = courseService;
    }

    @Override
    public ResponseEntity<ApiResponse<PageResponse<CourseResponseDTO>>> getCourses(
            String keyword, String level, String academicYear, int page, int size) {
        PageResponse<CourseResponseDTO> response = courseService.getCourses(keyword, level, academicYear, page, size);
        return ResponseEntity.ok(ApiResponse.ok(response));
    }

    @Override
    public ResponseEntity<ApiResponse<Map<String, Long>>> getCourseCounts() {
        Map<String, Long> counts = courseService.getCourseCounts();
        return ResponseEntity.ok(ApiResponse.ok(counts));
    }

    @Override
    public ResponseEntity<ApiResponse<CourseResponseDTO>> getCourseByCode(String code) {
        CourseResponseDTO response = courseService.getCourseByCode(code);
        return ResponseEntity.ok(ApiResponse.ok(response));
    }

    @Override
    public ResponseEntity<ApiResponse<CourseResponseDTO>> createCourse(CourseRequestDTO request) {
        CourseResponseDTO response = courseService.createCourse(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok(MessageConstants.MSG_CREATED, response));
    }

    @Override
    public ResponseEntity<ApiResponse<CourseResponseDTO>> updateCourse(String code, CourseRequestDTO request) {
        CourseResponseDTO response = courseService.updateCourse(code, request);
        return ResponseEntity.ok(ApiResponse.ok(MessageConstants.MSG_UPDATED, response));
    }

    @Override
    public ResponseEntity<ApiResponse<Void>> deleteCourse(String code) {
        courseService.deleteCourse(code);
        return ResponseEntity.ok(ApiResponse.ok(MessageConstants.MSG_DELETED, null));
    }
}
