package com.example.final_web.service;

import com.example.final_web.common.PageResponse;
import com.example.final_web.dto.CourseRequestDTO;
import com.example.final_web.dto.CourseResponseDTO;

import java.util.Map;

public interface CourseService {
    PageResponse<CourseResponseDTO> getCourses(String keyword, String level, String academicYear, int page, int size);
    CourseResponseDTO getCourseByCode(String courseCode);
    CourseResponseDTO createCourse(CourseRequestDTO request);
    CourseResponseDTO updateCourse(String courseCode, CourseRequestDTO request);
    void deleteCourse(String courseCode);
    Map<String, Long> getCourseCounts();
}
