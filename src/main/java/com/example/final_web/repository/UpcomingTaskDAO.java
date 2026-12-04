package com.example.final_web.repository;

import com.example.final_web.entity.UpcomingTask;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface UpcomingTaskDAO extends JpaRepository<UpcomingTask, Integer> {

    @Query("SELECT t FROM UpcomingTask t WHERE " +
           "(t.isDeleted = false OR t.isDeleted IS NULL) " +
           "AND (:userId IS NULL OR t.assignedTo.userId = :userId) " +
           "AND (:keyword IS NULL OR LOWER(t.taskName) LIKE LOWER(CONCAT('%', :keyword, '%')) " +
           "OR LOWER(t.assignedPersonName) LIKE LOWER(CONCAT('%', :keyword, '%'))) " +
           "AND (:status IS NULL OR t.status = :status) " +
           "AND (:module IS NULL OR t.managementModule = :module)")
    Page<UpcomingTask> searchTasks(@Param("userId") Integer userId,
                                   @Param("keyword") String keyword,
                                   @Param("status") String status,
                                   @Param("module") String module,
                                   Pageable pageable);

    @Query("SELECT t FROM UpcomingTask t WHERE (t.isDeleted = false OR t.isDeleted IS NULL) ORDER BY t.dueDate ASC LIMIT 5")
    List<UpcomingTask> findTop5ActiveTasks();

    @Query("SELECT t FROM UpcomingTask t WHERE t.assignedTo.userId = :userId AND (t.isDeleted = false OR t.isDeleted IS NULL) ORDER BY t.dueDate ASC LIMIT 5")
    List<UpcomingTask> findTop5ActiveTasksByUserId(@Param("userId") Integer userId);
}
