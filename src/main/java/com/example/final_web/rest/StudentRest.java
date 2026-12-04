package com.example.final_web.rest;

import com.example.final_web.common.APIConstants;
import com.example.final_web.common.ApiResponse;
import com.example.final_web.dto.PageResponse;
import com.example.final_web.dto.StudentRequestDTO;
import com.example.final_web.dto.StudentResponseDTO;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RequestMapping(APIConstants.STUDENTS_API)
public interface StudentRest {

    @GetMapping
    ResponseEntity<ApiResponse<PageResponse<StudentResponseDTO>>> getStudents(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String className,
            @RequestParam(required = false) String cohort,
            @RequestParam(defaultValue = APIConstants.DEFAULT_PAGE_NUMBER) int page,
            @RequestParam(defaultValue = APIConstants.DEFAULT_PAGE_SIZE) int size);

    @GetMapping("/{code}")
    ResponseEntity<ApiResponse<StudentResponseDTO>> getStudentByCode(@PathVariable String code);

    @PostMapping
    ResponseEntity<ApiResponse<StudentResponseDTO>> createStudent(@Valid @RequestBody StudentRequestDTO request);

    @PutMapping("/{code}")
    ResponseEntity<ApiResponse<StudentResponseDTO>> updateStudent(
            @PathVariable String code,
            @Valid @RequestBody StudentRequestDTO request);

    @DeleteMapping("/{code}")
    ResponseEntity<ApiResponse<Void>> deleteStudent(@PathVariable String code);
}
