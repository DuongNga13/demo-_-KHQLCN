package com.example.final_web.service.impl;

import com.example.final_web.common.exception.DuplicateResourceException;
import com.example.final_web.common.MessageConstants;
import com.example.final_web.common.PageResponse;
import com.example.final_web.common.exception.ResourceNotFoundException;
import com.example.final_web.DAO.StudentRepository;
import com.example.final_web.DAO.UserRepository;
import com.example.final_web.dto.StudentRequestDTO;
import com.example.final_web.dto.StudentResponseDTO;
import com.example.final_web.Entity.Student;
import com.example.final_web.Entity.User;
import com.example.final_web.service.StudentService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class StudentServiceImpl implements StudentService {

    private final StudentRepository studentRepository;
    private final UserRepository userRepository;

    public StudentServiceImpl(StudentRepository studentRepository, UserRepository userRepository) {
        this.studentRepository = studentRepository;
        this.userRepository = userRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<StudentResponseDTO> getStudents(String keyword, String className, String cohort, int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<Student> studentPage = studentRepository.searchStudents(keyword, className, cohort, pageable);
        List<StudentResponseDTO> dtos = studentPage.getContent().stream()
                .map(Student::toDTO)
                .toList();
        return PageResponse.of(studentPage, dtos);
    }

    @Override
    @Transactional(readOnly = true)
    public StudentResponseDTO getStudentByCode(String studentCode) {
        if (studentCode == null || studentCode.trim().isEmpty()) {
            throw new ResourceNotFoundException("Mã sinh viên không được để trống.");
        }
        Student student = studentRepository.findById(studentCode)
                .orElseThrow(() -> new ResourceNotFoundException(MessageConstants.ERR_EDU_001 + ": " + studentCode));

        if (Boolean.TRUE.equals(student.getIsDeleted())) {
            throw new ResourceNotFoundException("Sinh viên với mã " + studentCode + " đã bị xóa khỏi hệ thống.");
        }
        return Student.toDTO(student);
    }

    @Override
    public StudentResponseDTO createStudent(StudentRequestDTO request) {
        if (studentRepository.existsById(request.getStudentCode())) {
            Student existing = studentRepository.findById(request.getStudentCode()).orElse(null);
            if (existing != null && !Boolean.TRUE.equals(existing.getIsDeleted())) {
                throw new DuplicateResourceException(MessageConstants.ERR_EDU_002 + " (Mã sinh viên '" + request.getStudentCode() + "' đã tồn tại)");
            }
        }
        User user = userRepository.findById(request.getUserId())
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy người dùng liên kết với ID: " + request.getUserId()));

        if (Boolean.TRUE.equals(user.getIsDeleted())) {
            throw new ResourceNotFoundException("Người dùng liên kết với ID " + request.getUserId() + " đã bị xóa.");
        }

        Student student = Student.toEntity(request, user);
        student.setIsDeleted(Boolean.FALSE);
        return Student.toDTO(studentRepository.save(student));
    }

    @Override
    public StudentResponseDTO updateStudent(String studentCode, StudentRequestDTO request) {
        if (studentCode == null || studentCode.trim().isEmpty()) {
            throw new ResourceNotFoundException("Mã sinh viên không được để trống.");
        }
        Student student = studentRepository.findById(studentCode)
                .orElseThrow(() -> new ResourceNotFoundException(MessageConstants.ERR_EDU_001 + ": " + studentCode));

        if (Boolean.TRUE.equals(student.getIsDeleted())) {
            throw new ResourceNotFoundException("Sinh viên với mã " + studentCode + " đã bị xóa, không thể cập nhật.");
        }

        User user = null;
        if (request.getUserId() != null) {
            user = userRepository.findById(request.getUserId())
                    .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy người dùng với ID: " + request.getUserId()));
            if (Boolean.TRUE.equals(user.getIsDeleted())) {
                throw new ResourceNotFoundException("Người dùng liên kết với ID " + request.getUserId() + " đã bị xóa.");
            }
        }
        Student.updateEntity(student, request, user);
        return Student.toDTO(studentRepository.save(student));
    }

    @Override
    public void deleteStudent(String studentCode) {
        if (studentCode == null || studentCode.trim().isEmpty()) {
            throw new ResourceNotFoundException("Mã sinh viên không được để trống.");
        }
        Student student = studentRepository.findById(studentCode)
                .orElseThrow(() -> new ResourceNotFoundException(MessageConstants.ERR_EDU_001 + ": " + studentCode));

        if (Boolean.TRUE.equals(student.getIsDeleted())) {
            throw new ResourceNotFoundException("Sinh viên với mã " + studentCode + " đã bị xóa trước đó.");
        }

        // Soft Delete (Xóa mềm)
        student.setIsDeleted(Boolean.TRUE);
        studentRepository.save(student);
    }
}
