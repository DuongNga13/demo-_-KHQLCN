package com.example.final_web.service;

import com.example.final_web.common.PageResponse;
import com.example.final_web.dto.StudentRequestDTO;
import com.example.final_web.dto.StudentResponseDTO;

public interface StudentService {
    PageResponse<StudentResponseDTO> getStudents(String keyword, String className, String cohort, int page, int size);
    StudentResponseDTO getStudentByCode(String studentCode);
    StudentResponseDTO createStudent(StudentRequestDTO request);
    StudentResponseDTO updateStudent(String studentCode, StudentRequestDTO request);
    void deleteStudent(String studentCode);
}
