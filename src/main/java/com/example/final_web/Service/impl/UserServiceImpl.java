package com.example.final_web.service.impl;

import com.example.final_web.common.MessageConstants;
import com.example.final_web.dto.PageResponse;
import com.example.final_web.dto.UserPageResponseDTO;
import com.example.final_web.common.exception.BadRequestException;
import com.example.final_web.common.exception.DuplicateResourceException;
import com.example.final_web.common.exception.ForbiddenException;
import com.example.final_web.common.exception.ResourceNotFoundException;
import com.example.final_web.dao.UserCrudDao;
import com.example.final_web.dto.UserRequestDTO;
import com.example.final_web.dto.UserResponseDTO;
import com.example.final_web.entity.DoctoralCandidate;
import com.example.final_web.entity.GuidanceAssignment;
import com.example.final_web.entity.LecturerProfile;
import com.example.final_web.entity.ResearchProject;
import com.example.final_web.entity.ScientificPublication;
import com.example.final_web.entity.User;
import com.example.final_web.repository.DoctoralCandidateDAO;
import com.example.final_web.repository.GuidanceAssignmentDAO;
import com.example.final_web.repository.LecturerProfileDAO;
import com.example.final_web.repository.ResearchProjectDAO;
import com.example.final_web.repository.ScientificPublicationDAO;
import com.example.final_web.repository.UserDAO;
import com.example.final_web.service.UserService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
@Transactional
public class UserServiceImpl implements UserService {

    private static final String SOLE_ADMIN_USERNAME = "admin";
    private static final String ROLE_ADMIN = "Admin";

    private final UserDAO userRepository;
    private final UserCrudDao userCrudDao;
    private final LecturerProfileDAO lecturerProfileDAO;
    private final ResearchProjectDAO researchProjectDAO;
    private final ScientificPublicationDAO publicationDAO;
    private final GuidanceAssignmentDAO guidanceDAO;
    private final DoctoralCandidateDAO candidateDAO;

    public UserServiceImpl(UserDAO userRepository,
                           UserCrudDao userCrudDao,
                           LecturerProfileDAO lecturerProfileDAO,
                           ResearchProjectDAO researchProjectDAO,
                           ScientificPublicationDAO publicationDAO,
                           GuidanceAssignmentDAO guidanceDAO,
                           DoctoralCandidateDAO candidateDAO) {
        this.userCrudDao = userCrudDao;
        this.userRepository = userRepository;
        this.lecturerProfileDAO = lecturerProfileDAO;
        this.researchProjectDAO = researchProjectDAO;
        this.publicationDAO = publicationDAO;
        this.guidanceDAO = guidanceDAO;
        this.candidateDAO = candidateDAO;
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<UserResponseDTO> getUsers(String keyword, String department, String role, String status, int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("userId").descending());
        Page<User> usersPage = userRepository.searchUsers(keyword, department, role, status, pageable);
        List<UserResponseDTO> dtos = usersPage.getContent().stream()
                .map(User::toDTO)
                .toList();
        long totalUsers = userRepository.countActiveNotDeletedUsers();
        long activeUsers = userRepository.countByStatus(AuthServiceImpl.STATUS_ACTIVE);
        return UserPageResponseDTO.of(usersPage, dtos, totalUsers, activeUsers);
    }

    @Override
    @Transactional(readOnly = true)
    public Map<String, Long> getUserStats() {
        long totalUsers = userRepository.countActiveNotDeletedUsers();
        long activeUsers = userRepository.countByStatus(AuthServiceImpl.STATUS_ACTIVE);
        return Map.of(
                "totalUsers", totalUsers,
                "activeUsers", activeUsers
        );
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<UserResponseDTO> getPendingLecturers(int page, int size) {
        return getUsers(null, null, "Lecturer", AuthServiceImpl.STATUS_PENDING, page, size);
    }

    @Override
    @Transactional(readOnly = true)
    public UserResponseDTO getUserById(Integer userId) {
        return User.toDTO(findActiveUserById(userId));
    }

    @Override
    public UserResponseDTO createUser(UserRequestDTO request) {
        if (ROLE_ADMIN.equalsIgnoreCase(request.getRole())) {
            throw new ForbiddenException(MessageConstants.ERR_AUTH_013);
        }
        if (userRepository.existsByUsername(request.getUsername())) {
            throw new DuplicateResourceException(MessageConstants.ERR_AUTH_003);
        }
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new DuplicateResourceException(MessageConstants.ERR_AUTH_004);
        }

        User user = User.toEntity(request);
        user.setIsDeleted(Boolean.FALSE);
        User saved = userCrudDao.save(user);
        return User.toDTO(saved);
    }

    @Override
    public UserResponseDTO updateUser(Integer userId, UserRequestDTO request) {
        User user = findActiveUserById(userId);

        boolean isSoleAdmin = SOLE_ADMIN_USERNAME.equalsIgnoreCase(user.getUsername());
        if (!isSoleAdmin && request.getRole() != null && ROLE_ADMIN.equalsIgnoreCase(request.getRole())) {
            throw new ForbiddenException(MessageConstants.ERR_AUTH_013);
        }

        if (request.getUsername() != null && !request.getUsername().equals(user.getUsername())) {
            if (userRepository.existsByUsername(request.getUsername())) {
                throw new DuplicateResourceException(MessageConstants.ERR_AUTH_003);
            }
        }
        if (request.getEmail() != null && !request.getEmail().equals(user.getEmail())) {
            if (userRepository.existsByEmail(request.getEmail())) {
                throw new DuplicateResourceException(MessageConstants.ERR_AUTH_004);
            }
        }

        User.updateEntity(user, request);
        User updated = userCrudDao.save(user);
        return User.toDTO(updated);
    }

    @Override
    public void deleteUser(Integer userId) {
        User user = findActiveUserById(userId);
        ensureNotSoleAdmin(user);

        user.setIsDeleted(Boolean.TRUE);
        user.setStatus("Đã xóa");
        userCrudDao.save(user);
    }

    @Override
    public UserResponseDTO changeStatus(Integer userId, String status) {
        User user = findActiveUserById(userId);
        if (!AuthServiceImpl.STATUS_ACTIVE.equalsIgnoreCase(status)) {
            ensureNotSoleAdmin(user);
        }

        user.setStatus(status);
        return User.toDTO(userCrudDao.save(user));
    }

    @Override
    public UserResponseDTO approveLecturer(Integer userId) {
        User user = findActiveUserById(userId);
        if (!AuthServiceImpl.STATUS_PENDING.equalsIgnoreCase(user.getStatus())) {
            throw new BadRequestException(MessageConstants.ERR_AUTH_012);
        }
        user.setStatus(AuthServiceImpl.STATUS_ACTIVE);
        return User.toDTO(userCrudDao.save(user));
    }

    @Override
    public UserResponseDTO rejectLecturer(Integer userId) {
        User user = findActiveUserById(userId);
        if (!AuthServiceImpl.STATUS_PENDING.equalsIgnoreCase(user.getStatus())) {
            throw new BadRequestException(MessageConstants.ERR_AUTH_012);
        }
        user.setStatus(AuthServiceImpl.STATUS_REJECTED);
        return User.toDTO(userCrudDao.save(user));
    }

    @Override
    @Transactional(readOnly = true)
    public Map<String, Object> getLecturerWorks(Integer userId) {
        User user = findActiveUserById(userId);
        String fullNameLower = user.getFullName() != null ? user.getFullName().toLowerCase() : "";
        String shortName = fullNameLower
                .replace("pgs.ts.", "")
                .replace("gs.ts.", "")
                .replace("ts.", "")
                .replace("ths.", "")
                .trim();

        LecturerProfile profile = lecturerProfileDAO.findAll().stream()
                .filter(lp -> !Boolean.TRUE.equals(lp.getIsDeleted())
                        && lp.getUser() != null
                        && user.getUserId().equals(lp.getUser().getUserId()))
                .findFirst()
                .orElse(null);

        List<Map<String, Object>> projects = researchProjectDAO.findAll().stream()
                .filter(p -> !Boolean.TRUE.equals(p.getIsDeleted()))
                .filter(p -> (p.getLeadResearcher() != null && user.getUserId().equals(p.getLeadResearcher().getUserId()))
                        || (!shortName.isEmpty() && p.getMemberList() != null && p.getMemberList().toLowerCase().contains(shortName)))
                .map(p -> {
                    Map<String, Object> m = new LinkedHashMap<>();
                    m.put("id", p.getProjectId());
                    m.put("code", p.getProjectCode());
                    m.put("title", p.getProjectTitle());
                    m.put("type", p.getProjectType());
                    m.put("status", p.getStatus());
                    return m;
                })
                .toList();

        List<Map<String, Object>> publications = publicationDAO.findAll().stream()
                .filter(pub -> !Boolean.TRUE.equals(pub.getIsDeleted()))
                .filter(pub -> (!shortName.isEmpty() && pub.getAuthorNames() != null && pub.getAuthorNames().toLowerCase().contains(shortName))
                        || (pub.getResearchProject() != null && pub.getResearchProject().getLeadResearcher() != null
                            && user.getUserId().equals(pub.getResearchProject().getLeadResearcher().getUserId())))
                .map(pub -> {
                    Map<String, Object> m = new LinkedHashMap<>();
                    m.put("id", pub.getPublicationId());
                    m.put("title", pub.getTitle());
                    m.put("type", pub.getJournalConferenceType());
                    m.put("venue", pub.getJournalName() != null ? pub.getJournalName() : pub.getConferenceName());
                    m.put("status", pub.getStatus());
                    return m;
                })
                .toList();

        List<Map<String, Object>> guidances = guidanceDAO.findAll().stream()
                .filter(g -> !Boolean.TRUE.equals(g.getIsDeleted()))
                .filter(g -> g.getAdvisor() != null && user.getUserId().equals(g.getAdvisor().getUserId()))
                .map(g -> {
                    Map<String, Object> m = new LinkedHashMap<>();
                    m.put("id", g.getAssignmentId());
                    m.put("title", g.getTopicTitle());
                    m.put("type", g.getGuidanceType());
                    m.put("studentName", g.getStudent() != null && g.getStudent().getUser() != null ? g.getStudent().getUser().getFullName() : "");
                    m.put("status", g.getStatus());
                    return m;
                })
                .toList();

        List<Map<String, Object>> candidates = candidateDAO.findAll().stream()
                .filter(c -> !Boolean.TRUE.equals(c.getIsDeleted()))
                .filter(c -> (c.getPrimaryAdvisor() != null && user.getUserId().equals(c.getPrimaryAdvisor().getUserId()))
                        || (!shortName.isEmpty() && c.getAdvisorNames() != null && c.getAdvisorNames().toLowerCase().contains(shortName)))
                .map(c -> {
                    Map<String, Object> m = new LinkedHashMap<>();
                    m.put("id", c.getCandidateId());
                    m.put("name", c.getCandidateName());
                    m.put("title", c.getDissertationTitle());
                    m.put("cohort", c.getAcademicYearCohort());
                    m.put("status", c.getResearchStatus());
                    return m;
                })
                .toList();

        Map<String, Object> profileMap = new LinkedHashMap<>();
        if (profile != null) {
            profileMap.put("academicTitle", profile.getAcademicTitle());
            profileMap.put("position", profile.getPosition());
            profileMap.put("specialization", profile.getSpecialization());
            profileMap.put("lecturerRank", profile.getLecturerRank());
            profileMap.put("englishCertificate", profile.getEnglishCertificate());
            profileMap.put("itCertificate", profile.getItCertificate());
        }

        Map<String, Object> summary = new LinkedHashMap<>();
        summary.put("projectCount", projects.size());
        summary.put("publicationCount", publications.size());
        summary.put("guidanceCount", guidances.size());
        summary.put("candidateCount", candidates.size());
        summary.put("totalWorks", projects.size() + publications.size() + guidances.size() + candidates.size());

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("user", User.toDTO(user));
        result.put("profile", profileMap);
        result.put("summary", summary);
        result.put("projects", projects);
        result.put("publications", publications);
        result.put("guidances", guidances);
        result.put("candidates", candidates);
        return result;
    }

    private User findActiveUserById(Integer userId) {
        if (userId == null) {
            throw new BadRequestException(MessageConstants.ERR_COMMON_ID_REQUIRED);
        }
        User user = userCrudDao.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException(MessageConstants.withId(MessageConstants.ERR_USER_NOT_FOUND_ID, userId)));

        if (Boolean.TRUE.equals(user.getIsDeleted())) {
            throw new ResourceNotFoundException(MessageConstants.withId(MessageConstants.ERR_USER_DELETED_ID, userId));
        }
        return user;
    }

    private void ensureNotSoleAdmin(User user) {
        if (SOLE_ADMIN_USERNAME.equalsIgnoreCase(user.getUsername())
                || ROLE_ADMIN.equalsIgnoreCase(user.getRole())) {
            throw new ForbiddenException(MessageConstants.ERR_AUTH_014);
        }
    }
}
