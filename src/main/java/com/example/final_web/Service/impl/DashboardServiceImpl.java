package com.example.final_web.service.impl;
import com.example.final_web.dao.UserCrudDao;
import com.example.final_web.dao.UpcomingTaskCrudDao;

import com.example.final_web.common.MessageConstants;
import com.example.final_web.dto.PageResponse;
import com.example.final_web.common.exception.ResourceNotFoundException;
import com.example.final_web.repository.*;
import com.example.final_web.dto.DashboardOverviewDTO;
import com.example.final_web.dto.UpcomingTaskRequestDTO;
import com.example.final_web.dto.UpcomingTaskResponseDTO;
import com.example.final_web.entity.UpcomingTask;
import com.example.final_web.entity.User;
import com.example.final_web.dao.CustomDashboardDao;
import com.example.final_web.service.DashboardService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;

@Service
@Transactional
public class DashboardServiceImpl implements DashboardService {

    private final ResearchProjectDAO projectRepository;
    private final ScientificPublicationDAO publicationRepository;
    private final GuidanceAssignmentDAO guidanceRepository;
    private final InternationalConferenceDAO conferenceRepository;
    private final UpcomingTaskDAO taskRepository;
    private final UpcomingTaskCrudDao taskCrudDao;
    private final UserDAO userRepository;
    private final UserCrudDao userCrudDao;
    private final CustomDashboardDao customDashboardDao;

    public DashboardServiceImpl(ResearchProjectDAO projectRepository,
                                ScientificPublicationDAO publicationRepository,
                                GuidanceAssignmentDAO guidanceRepository,
                                InternationalConferenceDAO conferenceRepository,
                                UpcomingTaskDAO taskRepository,
                                UserDAO userRepository,
                                CustomDashboardDao customDashboardDao, UpcomingTaskCrudDao taskCrudDao, UserCrudDao userCrudDao) {
        this.taskCrudDao = taskCrudDao;
        this.userCrudDao = userCrudDao;
        this.projectRepository = projectRepository;
        this.publicationRepository = publicationRepository;
        this.guidanceRepository = guidanceRepository;
        this.conferenceRepository = conferenceRepository;
        this.taskRepository = taskRepository;
        this.userRepository = userRepository;
        this.customDashboardDao = customDashboardDao;
    }

    @Override
    @Transactional(readOnly = true)
    public DashboardOverviewDTO getDashboardOverview(Integer userId, String role) {
        boolean isScopedUser = isScopedRole(role) && userId != null;

        long totalProjects;
        long totalPubs;
        long intlPubs;
        long totalGuidance;
        List<UpcomingTaskResponseDTO> tasks;

        if (isScopedUser) {
            String fullName = userCrudDao.findById(userId)
                    .map(User::getFullName)
                    .orElse(null);

            totalProjects = projectRepository.countActiveProjectsByLeadResearcher(userId);
            totalPubs = publicationRepository.countActivePublicationsForUser(userId, fullName);
            intlPubs = publicationRepository.countInternationalPublicationsForUser(userId, fullName);
            totalGuidance = isStudentRole(role)
                    ? guidanceRepository.countActiveGuidanceByStudentUserId(userId)
                    : guidanceRepository.countActiveGuidanceByAdvisor(userId);
            tasks = taskRepository.findTop5ActiveTasksByUserId(userId).stream()
                    .map(UpcomingTask::toDTO)
                    .toList();
        } else {
            totalProjects = projectRepository.countActiveProjects();
            totalPubs = publicationRepository.countActivePublications();
            intlPubs = publicationRepository.countByJournalConferenceType("Tạp chí quốc tế")
                    + publicationRepository.countByJournalConferenceType("Hội thảo quốc tế");
            totalGuidance = guidanceRepository.countActiveGuidance();
            tasks = taskRepository.findTop5ActiveTasks().stream()
                    .map(UpcomingTask::toDTO)
                    .toList();
        }

        long totalConferences = conferenceRepository.countActiveConferences();
        long upcomingConfs = customDashboardDao.countUpcomingInternationalConferences();

        Map<String, Long> fieldDistribution = customDashboardDao.getResearchFieldDistribution();
        Map<String, Map<String, Long>> semesterPublications = customDashboardDao.getPublicationsBySemesterAndScope();

        DashboardOverviewDTO overview = new DashboardOverviewDTO();
        overview.setTotalResearchProjects(totalProjects);
        overview.setTotalScientificPublications(totalPubs);
        overview.setTotalInternationalPublications(intlPubs);
        overview.setTotalGuidanceActivities(totalGuidance);
        overview.setTotalInternationalConferences(totalConferences);
        overview.setUpcomingConferencesCount(upcomingConfs);
        overview.setFieldDistribution(fieldDistribution);
        overview.setSemesterPublications(semesterPublications);
        overview.setUpcomingTasks(tasks);

        return overview;
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<UpcomingTaskResponseDTO> getUpcomingTasks(Integer userId, String role, String keyword, String status, String module, int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("dueDate").ascending());
        Integer filterUserId = (isScopedRole(role) && userId != null) ? userId : null;
        Page<UpcomingTask> taskPage = taskRepository.searchTasks(filterUserId, keyword, status, module, pageable);
        List<UpcomingTaskResponseDTO> dtos = taskPage.getContent().stream()
                .map(UpcomingTask::toDTO)
                .toList();
        return PageResponse.of(taskPage, dtos);
    }

    private boolean isScopedRole(String role) {
        if (role == null || role.isBlank()) {
            return false;
        }
        String lower = role.trim().toLowerCase();
        return !lower.contains("admin") && !lower.contains("quản trị");
    }

    private boolean isStudentRole(String role) {
        if (role == null) {
            return false;
        }
        String lower = role.trim().toLowerCase();
        return lower.contains("student") || lower.contains("sinh viên");
    }

    @Override
    public UpcomingTaskResponseDTO createUpcomingTask(UpcomingTaskRequestDTO request) {
        User assignedTo = findActiveUserIfPresent(request.getAssignedToId());
        UpcomingTask task = UpcomingTask.toEntity(request, assignedTo);
        task.setIsDeleted(Boolean.FALSE);
        return UpcomingTask.toDTO(taskCrudDao.save(task));
    }

    @Override
    public UpcomingTaskResponseDTO updateUpcomingTask(Integer taskId, UpcomingTaskRequestDTO request) {
        UpcomingTask task = findActiveTask(taskId);
        User assignedTo = findActiveUserIfPresent(request.getAssignedToId());
        UpcomingTask.updateEntity(task, request, assignedTo);
        return UpcomingTask.toDTO(taskCrudDao.save(task));
    }

    @Override
    public void deleteUpcomingTask(Integer taskId) {
        UpcomingTask task = findActiveTask(taskId);
        task.setIsDeleted(Boolean.TRUE);
        task.setStatus("Đã xóa");
        taskCrudDao.save(task);
    }

    private UpcomingTask findActiveTask(Integer taskId) {
        if (taskId == null) {
            throw new ResourceNotFoundException(MessageConstants.ERR_COMMON_ID_REQUIRED);
        }
        UpcomingTask task = taskCrudDao.findById(taskId)
                .orElseThrow(() -> new ResourceNotFoundException(MessageConstants.withId(MessageConstants.ERR_TASK_001, taskId)));
        if (Boolean.TRUE.equals(task.getIsDeleted())) {
            throw new ResourceNotFoundException(MessageConstants.withId(MessageConstants.ERR_TASK_DELETED_ID, taskId));
        }
        return task;
    }

    private User findActiveUserIfPresent(Integer userId) {
        if (userId == null) {
            return null;
        }
        User user = userCrudDao.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException(MessageConstants.withId(MessageConstants.ERR_USER_NOT_FOUND_ID, userId)));
        if (Boolean.TRUE.equals(user.getIsDeleted())) {
            throw new ResourceNotFoundException(MessageConstants.withId(MessageConstants.ERR_USER_DELETED_ID, userId));
        }
        return user;
    }
}
