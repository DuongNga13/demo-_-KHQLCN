package com.example.final_web.service.impl;
import com.example.final_web.dao.CourseCrudDao;
import com.example.final_web.dao.ResearchProjectCrudDao;
import com.example.final_web.dao.StudentCrudDao;
import com.example.final_web.dao.UserCrudDao;
import com.example.final_web.dao.GuidanceAssignmentCrudDao;

import com.example.final_web.common.exception.DuplicateResourceException;
import com.example.final_web.common.MessageConstants;
import com.example.final_web.common.PageResponse;
import com.example.final_web.common.exception.ResourceNotFoundException;
import com.example.final_web.repository.*;
import com.example.final_web.dto.GuidanceAssignmentRequestDTO;
import com.example.final_web.dto.GuidanceAssignmentResponseDTO;
import com.example.final_web.entity.*;
import com.example.final_web.dao.CustomGuidanceDao;
import com.example.final_web.service.GuidanceAssignmentService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class GuidanceAssignmentServiceImpl implements GuidanceAssignmentService {

    private final GuidanceAssignmentDAO guidanceRepository;
    private final GuidanceAssignmentCrudDao guidanceCrudDao;
    private final CustomGuidanceDao customGuidanceDao;
    private final UserDAO userRepository;
    private final UserCrudDao userCrudDao;
    private final StudentDAO studentRepository;
    private final StudentCrudDao studentCrudDao;
    private final ResearchProjectDAO projectRepository;
    private final ResearchProjectCrudDao projectCrudDao;
    private final CourseDAO courseRepository;
    private final CourseCrudDao courseCrudDao;

    public GuidanceAssignmentServiceImpl(GuidanceAssignmentDAO guidanceRepository,
                                         CustomGuidanceDao customGuidanceDao,
                                         UserDAO userRepository,
                                         StudentDAO studentRepository,
                                         ResearchProjectDAO projectRepository,
                                         CourseDAO courseRepository, GuidanceAssignmentCrudDao guidanceCrudDao, UserCrudDao userCrudDao, StudentCrudDao studentCrudDao, ResearchProjectCrudDao projectCrudDao, CourseCrudDao courseCrudDao) {
        this.guidanceCrudDao = guidanceCrudDao;
        this.userCrudDao = userCrudDao;
        this.studentCrudDao = studentCrudDao;
        this.projectCrudDao = projectCrudDao;
        this.courseCrudDao = courseCrudDao;
        this.guidanceRepository = guidanceRepository;
        this.customGuidanceDao = customGuidanceDao;
        this.userRepository = userRepository;
        this.studentRepository = studentRepository;
        this.projectRepository = projectRepository;
        this.courseRepository = courseRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<GuidanceAssignmentResponseDTO> getGuidanceAssignments(String guidanceType, String academicYear, String status, String keyword, int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<GuidanceAssignment> resultPage = customGuidanceDao.searchThesisGuidance(guidanceType, academicYear, status, keyword, pageable);
        List<GuidanceAssignmentResponseDTO> dtos = resultPage.getContent().stream()
                .map(GuidanceAssignment::toDTO)
                .toList();
        return PageResponse.of(resultPage, dtos);
    }

    @Override
    @Transactional(readOnly = true)
    public GuidanceAssignmentResponseDTO getGuidanceById(Integer assignmentId) {
        if (assignmentId == null) {
            throw new ResourceNotFoundException("ID phân công hướng dẫn không được để trống.");
        }
        GuidanceAssignment assignment = guidanceCrudDao.findById(assignmentId)
                .orElseThrow(() -> new ResourceNotFoundException(MessageConstants.ERR_EDU_005 + ": " + assignmentId));

        if (Boolean.TRUE.equals(assignment.getIsDeleted())) {
            throw new ResourceNotFoundException("Phân công hướng dẫn với ID " + assignmentId + " đã bị xóa khỏi hệ thống.");
        }
        return GuidanceAssignment.toDTO(assignment);
    }

    @Override
    public GuidanceAssignmentResponseDTO createGuidance(GuidanceAssignmentRequestDTO request) {
        if (request.getStudentCode() != null && request.getTopicTitle() != null) {
            if (guidanceRepository.existsByStudentCodeAndTopicTitle(request.getStudentCode(), request.getTopicTitle())) {
                throw new DuplicateResourceException("Phân công hướng dẫn cho sinh viên " + request.getStudentCode() + " với đề tài '" + request.getTopicTitle() + "' đã tồn tại.");
            }
        }

        User advisor;
        if (request.getAdvisorId() != null) {
            advisor = userCrudDao.findById(request.getAdvisorId())
                    .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy giảng viên với ID: " + request.getAdvisorId()));
            if (Boolean.TRUE.equals(advisor.getIsDeleted())) {
                throw new ResourceNotFoundException("Giảng viên với ID " + request.getAdvisorId() + " đã bị xóa khỏi hệ thống.");
            }
        } else {
            advisor = userRepository.findAll().stream()
                    .filter(u -> !Boolean.TRUE.equals(u.getIsDeleted()) && !"Student".equalsIgnoreCase(u.getRole()))
                    .findFirst()
                    .orElseGet(() -> userRepository.findAll().stream().findFirst()
                            .orElseThrow(() -> new ResourceNotFoundException("Chưa có dữ liệu giảng viên trong hệ thống.")));
        }

        String studentCode = (request.getStudentCode() != null && !request.getStudentCode().isBlank())
                ? request.getStudentCode().trim()
                : "SV-" + System.currentTimeMillis() % 100000;
        Student student = studentCrudDao.findById(studentCode).orElse(null);
        if (student == null) {
            student = studentRepository.findAll().stream()
                    .filter(s -> !Boolean.TRUE.equals(s.getIsDeleted()))
                    .findFirst()
                    .orElse(null);
            if (student == null) {
                User defaultStudentUser = userRepository.findByUsername("student").orElse(advisor);
                student = Student.builder()
                        .studentCode(studentCode)
                        .user(defaultStudentUser)
                        .className("VJU-K68")
                        .cohort("2025")
                        .major("Công nghệ thông tin")
                        .isDeleted(Boolean.FALSE)
                        .build();
                student = studentCrudDao.save(student);
            }
        } else if (Boolean.TRUE.equals(student.getIsDeleted())) {
            throw new ResourceNotFoundException("Sinh viên với mã " + studentCode + " đã bị xóa khỏi hệ thống.");
        }

        ResearchProject project = null;
        if (request.getProjectId() != null) {
            project = projectCrudDao.findById(request.getProjectId())
                    .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy đề tài nghiên cứu với ID: " + request.getProjectId()));
            if (Boolean.TRUE.equals(project.getIsDeleted())) {
                throw new ResourceNotFoundException("Đề tài nghiên cứu với ID " + request.getProjectId() + " đã bị xóa.");
            }
        }

        Course course = null;
        if (request.getCourseCode() != null && !request.getCourseCode().isEmpty()) {
            course = courseCrudDao.findById(request.getCourseCode())
                    .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy môn học với mã: " + request.getCourseCode()));
            if (Boolean.TRUE.equals(course.getIsDeleted())) {
                throw new ResourceNotFoundException("Môn học với mã " + request.getCourseCode() + " đã bị xóa.");
            }
        }

        GuidanceAssignment assignment = GuidanceAssignment.toEntity(request, advisor, student, project, course);
        assignment.setIsDeleted(Boolean.FALSE);
        return GuidanceAssignment.toDTO(guidanceCrudDao.save(assignment));
    }

    @Override
    public GuidanceAssignmentResponseDTO updateGuidance(Integer assignmentId, GuidanceAssignmentRequestDTO request) {
        if (assignmentId == null) {
            throw new ResourceNotFoundException("ID phân công hướng dẫn không được để trống.");
        }
        GuidanceAssignment assignment = guidanceCrudDao.findById(assignmentId)
                .orElseThrow(() -> new ResourceNotFoundException(MessageConstants.ERR_EDU_005 + ": " + assignmentId));

        if (Boolean.TRUE.equals(assignment.getIsDeleted())) {
            throw new ResourceNotFoundException("Phân công hướng dẫn với ID " + assignmentId + " đã bị xóa, không thể cập nhật.");
        }

        User advisor = null;
        if (request.getAdvisorId() != null) {
            advisor = userCrudDao.findById(request.getAdvisorId())
                    .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy giảng viên với ID: " + request.getAdvisorId()));
            if (Boolean.TRUE.equals(advisor.getIsDeleted())) {
                throw new ResourceNotFoundException("Giảng viên với ID " + request.getAdvisorId() + " đã bị xóa.");
            }
        }

        Student student = null;
        if (request.getStudentCode() != null && !request.getStudentCode().isBlank()) {
            student = studentCrudDao.findById(request.getStudentCode()).orElse(null);
            if (student != null && Boolean.TRUE.equals(student.getIsDeleted())) {
                throw new ResourceNotFoundException("Sinh viên với mã " + request.getStudentCode() + " đã bị xóa.");
            }
        }

        ResearchProject project = null;
        if (request.getProjectId() != null) {
            project = projectCrudDao.findById(request.getProjectId())
                    .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy đề tài với ID: " + request.getProjectId()));
            if (Boolean.TRUE.equals(project.getIsDeleted())) {
                throw new ResourceNotFoundException("Đề tài với ID " + request.getProjectId() + " đã bị xóa.");
            }
        }

        Course course = null;
        if (request.getCourseCode() != null && !request.getCourseCode().isEmpty()) {
            course = courseCrudDao.findById(request.getCourseCode())
                    .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy môn học với mã: " + request.getCourseCode()));
            if (Boolean.TRUE.equals(course.getIsDeleted())) {
                throw new ResourceNotFoundException("Môn học với mã " + request.getCourseCode() + " đã bị xóa.");
            }
        }

        GuidanceAssignment.updateEntity(assignment, request, advisor, student, project, course);
        return GuidanceAssignment.toDTO(guidanceCrudDao.save(assignment));
    }

    @Override
    public void deleteGuidance(Integer assignmentId) {
        if (assignmentId == null) {
            throw new ResourceNotFoundException("ID phân công hướng dẫn không được để trống.");
        }
        GuidanceAssignment assignment = guidanceCrudDao.findById(assignmentId)
                .orElseThrow(() -> new ResourceNotFoundException(MessageConstants.ERR_EDU_005 + ": " + assignmentId));

        if (Boolean.TRUE.equals(assignment.getIsDeleted())) {
            throw new ResourceNotFoundException("Phân công hướng dẫn với ID " + assignmentId + " đã bị xóa trước đó.");
        }

        // Soft Delete (Xóa mềm)
        assignment.setIsDeleted(Boolean.TRUE);
        assignment.setStatus("Đã xóa");
        guidanceCrudDao.save(assignment);
    }
}
