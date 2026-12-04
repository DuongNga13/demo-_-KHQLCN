package com.example.final_web.dto;

import org.springframework.data.domain.Page;

import java.util.List;

public class UserPageResponseDTO extends PageResponse<UserResponseDTO> {
    private long totalUsers;
    private long activeUsers;

    public UserPageResponseDTO() {
        super();
    }

    public UserPageResponseDTO(List<UserResponseDTO> content, int pageNo, int pageSize, long totalElements,
                               int totalPages, boolean last, long totalUsers, long activeUsers) {
        super(content, pageNo, pageSize, totalElements, totalPages, last);
        this.totalUsers = totalUsers;
        this.activeUsers = activeUsers;
    }

    public static UserPageResponseDTO of(Page<?> page, List<UserResponseDTO> mappedContent, long totalUsers, long activeUsers) {
        return new UserPageResponseDTO(
                mappedContent,
                page.getNumber(),
                page.getSize(),
                page.getTotalElements(),
                page.getTotalPages(),
                page.isLast(),
                totalUsers,
                activeUsers
        );
    }

    public long getTotalUsers() {
        return totalUsers;
    }

    public void setTotalUsers(long totalUsers) {
        this.totalUsers = totalUsers;
    }

    public long getActiveUsers() {
        return activeUsers;
    }

    public void setActiveUsers(long activeUsers) {
        this.activeUsers = activeUsers;
    }
}
