package com.example.final_web.service.impl;
import com.example.final_web.dao.UserPermissionCrudDao;
import com.example.final_web.dao.UserCrudDao;

import com.example.final_web.repository.UserDAO;
import com.example.final_web.repository.UserPermissionDAO;
import com.example.final_web.dto.ModulePermissionDTO;
import com.example.final_web.dto.UserPermissionRequestDTO;
import com.example.final_web.dto.UserPermissionResponseDTO;
import com.example.final_web.entity.User;
import com.example.final_web.entity.UserPermission;
import com.example.final_web.service.UserPermissionService;
import com.example.final_web.common.MessageConstants;
import com.example.final_web.common.exception.BadRequestException;
import com.example.final_web.common.exception.ResourceNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Service
public class UserPermissionServiceImpl implements UserPermissionService {

    private static final Set<String> VALID_MODULES = Set.of(
            "overview", "courses", "publications", "master-guide",
            "bachelor-guide", "student-research", "lecturer-topics", "phd",
            "lecturer-info", "certificate", "accounts", "conference"
    );

    private static final Set<String> TEACHER_WRITABLE_MODULES = Set.of(
            "overview", "publications", "master-guide",
            "bachelor-guide", "student-research", "lecturer-topics"
    );

    private static final Set<String> STUDENT_WRITABLE_MODULES = Set.of(
            "overview", "student-research"
    );

    private final UserDAO userDAO;
    private final UserCrudDao userCrudDao;
    private final UserPermissionDAO userPermissionDAO;
    private final UserPermissionCrudDao userPermissionCrudDao;

    public UserPermissionServiceImpl(UserDAO userDAO, UserPermissionDAO userPermissionDAO, UserCrudDao userCrudDao, UserPermissionCrudDao userPermissionCrudDao) {
        this.userCrudDao = userCrudDao;
        this.userPermissionCrudDao = userPermissionCrudDao;
        this.userDAO = userDAO;
        this.userPermissionDAO = userPermissionDAO;
    }

    @Override
    @Transactional(readOnly = true)
    public UserPermissionResponseDTO getUserPermissions(Integer userId) {
        User user = findActiveUser(userId);
        String normalizedRole = normalizeRoleKey(user.getRole());
        Map<String, ModulePermissionDTO> effective = buildDefaultPermissions(normalizedRole);

        List<UserPermission> overrides = userPermissionDAO.findByUserId(userId);
        for (UserPermission perm : overrides) {
            if (VALID_MODULES.contains(perm.getModuleKey())) {
                effective.put(perm.getModuleKey(), ModulePermissionDTO.builder()
                        .create(Boolean.TRUE.equals(perm.getCanCreate()))
                        .edit(Boolean.TRUE.equals(perm.getCanEdit()))
                        .delete(Boolean.TRUE.equals(perm.getCanDelete()))
                        .build());
            }
        }

        return UserPermissionResponseDTO.builder()
                .userId(user.getUserId())
                .code(user.getIdentifierCode())
                .email(user.getEmail())
                .role(normalizedRole)
                .modules(effective)
                .build();
    }

    @Override
    @Transactional
    public UserPermissionResponseDTO updateUserPermissions(Integer userId, UserPermissionRequestDTO request) {
        User user = findActiveUser(userId);
        String normalizedRole = normalizeRoleKey(request.getRole());

        user.setRole(toEntityRoleLabel(normalizedRole));
        userCrudDao.save(user);

        userPermissionDAO.deleteByUserId(userId);
        for (Map.Entry<String, ModulePermissionDTO> entry : request.getModules().entrySet()) {
            String moduleKey = entry.getKey();
            if (!VALID_MODULES.contains(moduleKey)) {
                throw new BadRequestException(MessageConstants.ERR_PERM_001 + " (" + moduleKey + ")");
            }
            ModulePermissionDTO dto = entry.getValue();
            if (dto == null) {
                continue;
            }
            userPermissionCrudDao.save(UserPermission.builder()
                    .userId(userId)
                    .moduleKey(moduleKey)
                    .canCreate(dto.isCreate())
                    .canEdit(dto.isEdit())
                    .canDelete(dto.isDelete())
                    .build());
        }

        return getUserPermissions(userId);
    }

    private User findActiveUser(Integer userId) {
        return userCrudDao.findById(userId)
                .filter(u -> !Boolean.TRUE.equals(u.getIsDeleted()))
                .orElseThrow(() -> new ResourceNotFoundException(MessageConstants.ERR_SYS_004));
    }

    private Map<String, ModulePermissionDTO> buildDefaultPermissions(String roleKey) {
        Map<String, ModulePermissionDTO> map = new LinkedHashMap<>();
        for (String mod : VALID_MODULES) {
            boolean canWrite = switch (roleKey) {
                case "admin" -> true;
                case "teacher" -> TEACHER_WRITABLE_MODULES.contains(mod);
                default -> STUDENT_WRITABLE_MODULES.contains(mod);
            };
            boolean canDelete = "admin".equals(roleKey);
            map.put(mod, ModulePermissionDTO.builder()
                    .create(canWrite)
                    .edit(canWrite)
                    .delete(canDelete)
                    .build());
        }
        return map;
    }

    private String normalizeRoleKey(String role) {
        if (role == null) {
            return "student";
        }
        String lower = role.trim().toLowerCase();
        if (lower.contains("admin") || lower.contains("quản trị")) {
            return "admin";
        }
        if (lower.contains("teacher") || lower.contains("lecturer") || lower.contains("giảng viên")) {
            return "teacher";
        }
        return "student";
    }

    private String toEntityRoleLabel(String roleKey) {
        return switch (roleKey) {
            case "admin" -> "Admin";
            case "teacher" -> "Lecturer";
            default -> "Student";
        };
    }
}
