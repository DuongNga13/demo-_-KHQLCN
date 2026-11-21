package com.example.final_web.service.impl;

import com.example.final_web.common.exception.DuplicateResourceException;
import com.example.final_web.common.MessageConstants;
import com.example.final_web.common.PageResponse;
import com.example.final_web.common.exception.ResourceNotFoundException;
import com.example.final_web.DAO.CourseRepository;
import com.example.final_web.dto.CourseRequestDTO;
import com.example.final_web.dto.CourseResponseDTO;
import com.example.final_web.Entity.Course;
import com.example.final_web.service.CourseService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@Transactional
public class CourseServiceImpl implements CourseService {

    private final CourseRepository courseRepository;

    public CourseServiceImpl(CourseRepository courseRepository) {
        this.courseRepository = courseRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<CourseResponseDTO> getCourses(String keyword, String level, String academicYear, int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<Course> coursePage = courseRepository.searchCourses(keyword, level, academicYear, pageable);
        List<CourseResponseDTO> dtos = coursePage.getContent().stream()
                .map(Course::toDTO)
                .toList();
        return PageResponse.of(coursePage, dtos);
    }

    @Override
    @Transactional(readOnly = true)
    public CourseResponseDTO getCourseByCode(String courseCode) {
        if (courseCode == null || courseCode.trim().isEmpty()) {
            throw new ResourceNotFoundException("Mã môn học không được để trống.");
        }
        Course course = courseRepository.findById(courseCode)
                .orElseThrow(() -> new ResourceNotFoundException(MessageConstants.ERR_EDU_003 + ": " + courseCode));

        if (Boolean.TRUE.equals(course.getIsDeleted())) {
            throw new ResourceNotFoundException("Môn học với mã " + courseCode + " đã bị xóa khỏi hệ thống.");
        }
        return Course.toDTO(course);
    }

    @Override
    public CourseResponseDTO createCourse(CourseRequestDTO request) {
        if (courseRepository.existsById(request.getCourseCode())) {
            Course existing = courseRepository.findById(request.getCourseCode()).orElse(null);
            if (existing != null && !Boolean.TRUE.equals(existing.getIsDeleted())) {
                throw new DuplicateResourceException(MessageConstants.ERR_EDU_004 + " (Mã môn học '" + request.getCourseCode() + "' đã tồn tại)");
            }
        }
        Course course = Course.toEntity(request);
        course.setIsDeleted(Boolean.FALSE);
        return Course.toDTO(courseRepository.save(course));
    }

    @Override
    public CourseResponseDTO updateCourse(String courseCode, CourseRequestDTO request) {
        if (courseCode == null || courseCode.trim().isEmpty()) {
            throw new ResourceNotFoundException("Mã môn học không được để trống.");
        }
        Course course = courseRepository.findById(courseCode)
                .orElseThrow(() -> new ResourceNotFoundException(MessageConstants.ERR_EDU_003 + ": " + courseCode));

        if (Boolean.TRUE.equals(course.getIsDeleted())) {
            throw new ResourceNotFoundException("Môn học với mã " + courseCode + " đã bị xóa, không thể cập nhật.");
        }

        Course.updateEntity(course, request);
        return Course.toDTO(courseRepository.save(course));
    }

    @Override
    public void deleteCourse(String courseCode) {
        if (courseCode == null || courseCode.trim().isEmpty()) {
            throw new ResourceNotFoundException("Mã môn học không được để trống.");
        }
        Course course = courseRepository.findById(courseCode)
                .orElseThrow(() -> new ResourceNotFoundException(MessageConstants.ERR_EDU_003 + ": " + courseCode));

        if (Boolean.TRUE.equals(course.getIsDeleted())) {
            throw new ResourceNotFoundException("Môn học với mã " + courseCode + " đã bị xóa trước đó.");
        }

        // Soft Delete (Xóa mềm)
        course.setIsDeleted(Boolean.TRUE);
        courseRepository.save(course);
    }

    @Override
    @Transactional(readOnly = true)
    public Map<String, Long> getCourseCounts() {
        Map<String, Long> counts = new HashMap<>();
        long total = courseRepository.countActiveCourses();
        long masterCount = courseRepository.countByEducationLevel("Thạc sĩ");
        long bachelorCount = courseRepository.countByEducationLevel("Đại học");

        counts.put("total", total);
        counts.put("master", masterCount);
        counts.put("bachelor", bachelorCount);
        return counts;
    }
}
