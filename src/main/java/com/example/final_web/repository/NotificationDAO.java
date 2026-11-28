package com.example.final_web.repository;

import com.example.final_web.entity.Notification;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface NotificationDAO extends JpaRepository<Notification, Integer> {

    @Query("""
        SELECT n FROM Notification n
        WHERE n.isDeleted = false
          AND (:userId IS NULL OR n.userId IS NULL OR n.userId = :userId)
          AND (:category IS NULL OR n.category = :category)
          AND (:isRead IS NULL OR n.isRead = :isRead)
        ORDER BY n.createdAt DESC
        """)
    Page<Notification> findFiltered(
            @Param("userId") Integer userId,
            @Param("category") String category,
            @Param("isRead") Boolean isRead,
            Pageable pageable);

    Optional<Notification> findByNotificationIdAndIsDeletedFalse(Integer notificationId);

    @Query("""
        SELECT COUNT(n) FROM Notification n
        WHERE n.isDeleted = false
          AND n.isRead = false
          AND (:userId IS NULL OR n.userId IS NULL OR n.userId = :userId)
        """)
    long countUnread(@Param("userId") Integer userId);

    @Modifying
    @Query("""
        UPDATE Notification n SET n.isRead = true
        WHERE n.isDeleted = false
          AND n.isRead = false
          AND (:userId IS NULL OR n.userId IS NULL OR n.userId = :userId)
        """)
    int markAllAsRead(@Param("userId") Integer userId);
}
