package com.example.final_web.service.impl;
import com.example.final_web.dao.CourseCrudDao;
import com.example.final_web.dao.ResearchProjectCrudDao;
import com.example.final_web.dao.StudentCrudDao;
import com.example.final_web.dao.UserCrudDao;
import com.example.final_web.dao.GuidanceAssignmentCrudDao;

import com.example.final_web.common.exception.DuplicateResourceException;
import com.example.final_web.common.MessageConstants;
import com.example.final_web.dto.PageResponse;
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
        return GuidanceAssignment.toDTO(findActiveGuidance(assignmentId));
    }

    @Override
    public GuidanceAssignmentResponseDTO createGuidance(GuidanceAssignmentRequestDTO request) {
        if (request.getStudentCode() != null && request.getTopicTitle() != null) {
            if (guidanceRepository.existsByStudentCodeAndTopicTitle(request.getStudentCode(), request.getTopicTitle())) {
                throw new DuplicateResourceException(MessageConstants.ERR_EDU_006);
            }
        }

        User advisor = (request.getAdvisorId() != null)
                ? findActiveLecturer(request.getAdvisorId())
                : userRepository.findAll().stream()
                    .filter(u -> !Boolean.TRUE.equals(u.getIsDeleted()) && !"Student".equalsIgnoreCase(u.getRole()))
                    .findFirst()
                    .orElseGet(() -> userRepository.findAll().stream().findFirst()
                            .orElseThrow(() -> new ResourceNotFoundException(MessageConstants.ERR_SYS_004)));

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
            throw new ResourceNotFoundException(MessageConstants.withId(MessageConstants.ERR_EDU_STUDENT_DELETED_CODE, studentCode));
        }

        ResearchProject project = findActiveProjectIfPresent(request.getProjectId());
        Course course = findActiveCourseIfPresent(request.getCourseCode());

        GuidanceAssignment assignment = GuidanceAssignment.toEntity(request, advisor, student, project, course);
        assignment.setIsDeleted(Boolean.FALSE);
        return GuidanceAssignment.toDTO(guidanceCrudDao.save(assignment));
    }

    @Override
    public GuidanceAssignmentResponseDTO updateGuidance(Integer assignmentId, GuidanceAssignmentRequestDTO request) {
        GuidanceAssignment assignment = findActiveGuidance(assignmentId);
        User advisor = (request.getAdvisorId() != null) ? findActiveLecturer(request.getAdvisorId()) : null;

        Student student = null;
        if (request.getStudentCode() != null && !request.getStudentCode().isBlank()) {
            student = studentCrudDao.findById(request.getStudentCode()).orElse(null);
            if (student != null && Boolean.TRUE.equals(student.getIsDeleted())) {
                throw new ResourceNotFoundException(MessageConstants.withId(MessageConstants.ERR_EDU_STUDENT_DELETED_CODE, request.getStudentCode()));
            }
        }

        ResearchProject project = findActiveProjectIfPresent(request.getProjectId());
        Course course = findActiveCourseIfPresent(request.getCourseCode());

        GuidanceAssignment.updateEntity(assignment, request, advisor, student, project, course);
        return GuidanceAssignment.toDTO(guidanceCrudDao.save(assignment));
    }

    @Override
    public GuidanceAssignmentResponseDTO approveGuidance(Integer assignmentId) {
        GuidanceAssignment assignment = findActiveGuidance(assignmentId);
        assignment.setStatus("Đã phê duyệt");
        return GuidanceAssignment.toDTO(guidanceCrudDao.save(assignment));
    }

    @Override
    public GuidanceAssignmentResponseDTO requestSupplement(Integer assignmentId, String note) {
        GuidanceAssignment assignment = findActiveGuidance(assignmentId);
        assignment.setStatus("Cần bổ sung");
        if (note != null && !note.trim().isEmpty()) {
            assignment.setEvaluationNotes(note.trim());
        }
        return GuidanceAssignment.toDTO(guidanceCrudDao.save(assignment));
    }

    @Override
    public void deleteGuidance(Integer assignmentId) {
        GuidanceAssignment assignment = findActiveGuidance(assignmentId);
        assignment.setIsDeleted(Boolean.TRUE);
        assignment.setStatus("Đã xóa");
        guidanceCrudDao.save(assignment);
    }

    private GuidanceAssignment findActiveGuidance(Integer assignmentId) {
        if (assignmentId == null) {
            throw new ResourceNotFoundException(MessageConstants.ERR_COMMON_ID_REQUIRED);
        }
        GuidanceAssignment assignment = guidanceCrudDao.findById(assignmentId)
                .orElseThrow(() -> new ResourceNotFoundException(MessageConstants.withId(MessageConstants.ERR_EDU_005, assignmentId)));
        if (Boolean.TRUE.equals(assignment.getIsDeleted())) {
            throw new ResourceNotFoundException(MessageConstants.withId(MessageConstants.ERR_EDU_GUIDANCE_DELETED_ID, assignmentId));
        }
        return assignment;
    }

    private User findActiveLecturer(Integer advisorId) {
        User advisor = userCrudDao.findById(advisorId)
                .orElseThrow(() -> new ResourceNotFoundException(MessageConstants.withId(MessageConstants.ERR_EDU_007, advisorId)));
        if (Boolean.TRUE.equals(advisor.getIsDeleted())) {
            throw new ResourceNotFoundException(MessageConstants.withId(MessageConstants.ERR_USER_DELETED_ID, advisorId));
        }
        return advisor;
    }

    private ResearchProject findActiveProjectIfPresent(Integer projectId) {
        if (projectId == null) return null;
        ResearchProject project = projectCrudDao.findById(projectId)
                .orElseThrow(() -> new ResourceNotFoundException(MessageConstants.withId(MessageConstants.ERR_DT_001, projectId)));
        if (Boolean.TRUE.equals(project.getIsDeleted())) {
            throw new ResourceNotFoundException(MessageConstants.withId(MessageConstants.ERR_DT_DELETED_ID, projectId));
        }
        return project;
    }

    private Course findActiveCourseIfPresent(String courseCode) {
        if (courseCode == null || courseCode.isEmpty()) return null;
        Course course = courseCrudDao.findById(courseCode)
                .orElseThrow(() -> new ResourceNotFoundException(MessageConstants.withId(MessageConstants.ERR_EDU_003, courseCode)));
        if (Boolean.TRUE.equals(course.getIsDeleted())) {
            throw new ResourceNotFoundException(MessageConstants.withId(MessageConstants.ERR_DT_007, courseCode));
        }
        return course;
    }
}
