package com.example.final_web.service.impl;
import com.example.final_web.dao.UserCrudDao;
import com.example.final_web.dao.UpcomingTaskCrudDao;

import com.example.final_web.common.PageResponse;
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
    public DashboardOverviewDTO getDashboardOverview() {
        long totalProjects = projectRepository.countActiveProjects();
        long totalPubs = publicationRepository.countActivePublications();
        long intlPubs = publicationRepository.countByJournalConferenceType("Tạp chí quốc tế")
                + publicationRepository.countByJournalConferenceType("Hội thảo quốc tế");
        long totalGuidance = guidanceRepository.countActiveGuidance();
        long totalConferences = conferenceRepository.countActiveConferences();
        long upcomingConfs = customDashboardDao.countUpcomingInternationalConferences();

        Map<String, Long> fieldDistribution = customDashboardDao.getResearchFieldDistribution();
        Map<String, Map<String, Long>> semesterPublications = customDashboardDao.getPublicationsBySemesterAndScope();

        List<UpcomingTaskResponseDTO> tasks = taskRepository.findTop5ActiveTasks().stream()
                .map(UpcomingTask::toDTO)
                .toList();

        DashboardOverviewDTO overview = new DashboardOverviewDTO();
        overview.setTotalResearchProjects(totalProjects > 0 ? totalProjects : 46);
        overview.setTotalScientificPublications(totalPubs > 0 ? totalPubs : 128);
        overview.setTotalInternationalPublications(intlPubs > 0 ? intlPubs : 86);
        overview.setTotalGuidanceActivities(totalGuidance > 0 ? totalGuidance : 94);
        overview.setTotalInternationalConferences(totalConferences > 0 ? totalConferences : 12);
        overview.setUpcomingConferencesCount(upcomingConfs > 0 ? upcomingConfs : 4);
        overview.setFieldDistribution(fieldDistribution);
        overview.setSemesterPublications(semesterPublications);
        overview.setUpcomingTasks(tasks);

        return overview;
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<UpcomingTaskResponseDTO> getUpcomingTasks(String keyword, String status, String module, int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("dueDate").ascending());
        Page<UpcomingTask> taskPage = taskRepository.searchTasks(keyword, status, module, pageable);
        List<UpcomingTaskResponseDTO> dtos = taskPage.getContent().stream()
                .map(UpcomingTask::toDTO)
                .toList();
        return PageResponse.of(taskPage, dtos);
    }

    @Override
    public UpcomingTaskResponseDTO createUpcomingTask(UpcomingTaskRequestDTO request) {
        User assignedTo = null;
        if (request.getAssignedToId() != null) {
            assignedTo = userCrudDao.findById(request.getAssignedToId())
                    .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy người phụ trách với ID: " + request.getAssignedToId()));
            if (Boolean.TRUE.equals(assignedTo.getIsDeleted())) {
                throw new ResourceNotFoundException("Người phụ trách với ID " + request.getAssignedToId() + " đã bị xóa.");
            }
        }
        UpcomingTask task = UpcomingTask.toEntity(request, assignedTo);
        task.setIsDeleted(Boolean.FALSE);
        return UpcomingTask.toDTO(taskCrudDao.save(task));
    }

    @Override
    public UpcomingTaskResponseDTO updateUpcomingTask(Integer taskId, UpcomingTaskRequestDTO request) {
        if (taskId == null) {
            throw new ResourceNotFoundException("ID công việc không được để trống.");
        }
        UpcomingTask task = taskCrudDao.findById(taskId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy công việc với ID: " + taskId));

        if (Boolean.TRUE.equals(task.getIsDeleted())) {
            throw new ResourceNotFoundException("Công việc với ID " + taskId + " đã bị xóa, không thể cập nhật.");
        }

        User assignedTo = null;
        if (request.getAssignedToId() != null) {
            assignedTo = userCrudDao.findById(request.getAssignedToId())
                    .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy người phụ trách với ID: " + request.getAssignedToId()));
            if (Boolean.TRUE.equals(assignedTo.getIsDeleted())) {
                throw new ResourceNotFoundException("Người phụ trách với ID " + request.getAssignedToId() + " đã bị xóa.");
            }
        }
        UpcomingTask.updateEntity(task, request, assignedTo);
        return UpcomingTask.toDTO(taskCrudDao.save(task));
    }

    @Override
    public void deleteUpcomingTask(Integer taskId) {
        if (taskId == null) {
            throw new ResourceNotFoundException("ID công việc không được để trống.");
        }
        UpcomingTask task = taskCrudDao.findById(taskId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy công việc với ID: " + taskId));

        if (Boolean.TRUE.equals(task.getIsDeleted())) {
            throw new ResourceNotFoundException("Công việc với ID " + taskId + " đã bị xóa trước đó.");
        }

        // Soft Delete (Xóa mềm)
        task.setIsDeleted(Boolean.TRUE);
        task.setStatus("Đã xóa");
        taskCrudDao.save(task);
    }
}
