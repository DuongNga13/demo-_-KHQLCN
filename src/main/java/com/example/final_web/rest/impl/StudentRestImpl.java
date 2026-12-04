package com.example.final_web.rest.impl;

import com.example.final_web.common.ApiResponse;
import com.example.final_web.common.MessageConstants;
import com.example.final_web.dto.PageResponse;
import com.example.final_web.dto.StudentRequestDTO;
import com.example.final_web.dto.StudentResponseDTO;
import com.example.final_web.rest.StudentRest;
import com.example.final_web.service.StudentService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class StudentRestImpl implements StudentRest {

    private final StudentService studentService;

    public StudentRestImpl(StudentService studentService) {
        this.studentService = studentService;
    }

    @Override
    public ResponseEntity<ApiResponse<PageResponse<StudentResponseDTO>>> getStudents(
            String keyword, String className, String cohort, int page, int size) {
        PageResponse<StudentResponseDTO> response = studentService.getStudents(keyword, className, cohort, page, size);
        return ResponseEntity.ok(ApiResponse.ok(response));
    }

    @Override
    public ResponseEntity<ApiResponse<StudentResponseDTO>> getStudentByCode(String code) {
        StudentResponseDTO response = studentService.getStudentByCode(code);
        return ResponseEntity.ok(ApiResponse.ok(response));
    }

    @Override
    public ResponseEntity<ApiResponse<StudentResponseDTO>> createStudent(StudentRequestDTO request) {
        StudentResponseDTO response = studentService.createStudent(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok(MessageConstants.MSG_CREATED, response));
    }

    @Override
    public ResponseEntity<ApiResponse<StudentResponseDTO>> updateStudent(String code, StudentRequestDTO request) {
        StudentResponseDTO response = studentService.updateStudent(code, request);
        return ResponseEntity.ok(ApiResponse.ok(MessageConstants.MSG_UPDATED, response));
    }

    @Override
    public ResponseEntity<ApiResponse<Void>> deleteStudent(String code) {
        studentService.deleteStudent(code);
        return ResponseEntity.ok(ApiResponse.ok(MessageConstants.MSG_DELETED, null));
    }
}
