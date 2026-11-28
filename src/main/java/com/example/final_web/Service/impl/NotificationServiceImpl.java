package com.example.final_web.service.impl;
import com.example.final_web.dao.NotificationCrudDao;

import com.example.final_web.repository.NotificationDAO;
import com.example.final_web.dto.NotificationPageDTO;
import com.example.final_web.dto.NotificationRequestDTO;
import com.example.final_web.dto.NotificationResponseDTO;
import com.example.final_web.entity.Notification;
import com.example.final_web.service.NotificationService;
import com.example.final_web.common.MessageConstants;
import com.example.final_web.common.PageResponse;
import com.example.final_web.common.exception.ResourceNotFoundException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class NotificationServiceImpl implements NotificationService {

    private final NotificationDAO notificationDAO;
    private final NotificationCrudDao notificationCrudDao;

    public NotificationServiceImpl(NotificationDAO notificationDAO, NotificationCrudDao notificationCrudDao) {
        this.notificationCrudDao = notificationCrudDao;
        this.notificationDAO = notificationDAO;
    }

    @Override
    @Transactional(readOnly = true)
    public NotificationPageDTO getNotifications(Integer userId, String category, Boolean isRead, int page, int size) {
        String cleanCategory = (category != null && !category.isBlank()) ? category.trim() : null;
        Page<Notification> notifPage = notificationDAO.findFiltered(
                userId, cleanCategory, isRead, PageRequest.of(Math.max(page, 0), Math.max(size, 1)));

        List<NotificationResponseDTO> items = notifPage.getContent().stream()
                .map(NotificationResponseDTO::fromEntity)
                .toList();

        long unreadCount = notificationDAO.countUnread(userId);
        return NotificationPageDTO.builder()
                .page(PageResponse.of(notifPage, items))
                .unreadCount(unreadCount)
                .build();
    }

    @Override
    @Transactional
    public NotificationResponseDTO createNotification(NotificationRequestDTO request) {
        Notification notification = Notification.builder()
                .userId(request.getUserId())
                .title(request.getTitle().trim())
                .content(request.getContent().trim())
                .category(request.getCategory().trim())
                .isRead(Boolean.FALSE)
                .isDeleted(Boolean.FALSE)
                .build();

        return NotificationResponseDTO.fromEntity(notificationCrudDao.save(notification));
    }

    @Override
    @Transactional
    public NotificationResponseDTO markAsRead(Integer id) {
        Notification notification = notificationDAO.findByNotificationIdAndIsDeletedFalse(id)
                .orElseThrow(() -> new ResourceNotFoundException(MessageConstants.ERR_NOTIF_001));

        notification.setIsRead(Boolean.TRUE);
        return NotificationResponseDTO.fromEntity(notificationCrudDao.save(notification));
    }

    @Override
    @Transactional
    public int markAllAsRead(Integer userId) {
        return notificationDAO.markAllAsRead(userId);
    }

    @Override
    @Transactional
    public void deleteNotification(Integer id) {
        Notification notification = notificationDAO.findByNotificationIdAndIsDeletedFalse(id)
                .orElseThrow(() -> new ResourceNotFoundException(MessageConstants.ERR_NOTIF_001));

        notification.setIsDeleted(Boolean.TRUE);
        notificationCrudDao.save(notification);
    }
}
