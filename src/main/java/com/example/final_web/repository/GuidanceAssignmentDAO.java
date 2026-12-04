package com.example.final_web.repository;

import com.example.final_web.entity.GuidanceAssignment;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface GuidanceAssignmentDAO extends JpaRepository<GuidanceAssignment, Integer> {

    @Query("SELECT g FROM GuidanceAssignment g WHERE g.advisor.userId = :advisorId AND (g.isDeleted = false OR g.isDeleted IS NULL)")
    List<GuidanceAssignment> findByAdvisorUserId(@Param("advisorId") Integer advisorId);

    @Query("SELECT g FROM GuidanceAssignment g WHERE g.student.studentCode = :studentCode AND (g.isDeleted = false OR g.isDeleted IS NULL)")
    List<GuidanceAssignment> findByStudentStudentCode(@Param("studentCode") String studentCode);

    @Query("SELECT CASE WHEN COUNT(g) > 0 THEN TRUE ELSE FALSE END FROM GuidanceAssignment g " +
           "WHERE g.student.studentCode = :studentCode AND g.topicTitle = :topicTitle AND (g.isDeleted = false OR g.isDeleted IS NULL)")
    boolean existsByStudentCodeAndTopicTitle(@Param("studentCode") String studentCode, @Param("topicTitle") String topicTitle);

    @Query("SELECT g FROM GuidanceAssignment g WHERE " +
           "(g.isDeleted = false OR g.isDeleted IS NULL) " +
           "AND (:guidanceType IS NULL OR g.guidanceType = :guidanceType) " +
           "AND (:status IS NULL OR g.status = :status) " +
           "AND (:academicYear IS NULL OR g.academicYear = :academicYear) " +
           "AND (:keyword IS NULL OR LOWER(g.topicTitle) LIKE LOWER(CONCAT('%', :keyword, '%')) " +
           "OR LOWER(g.student.studentCode) LIKE LOWER(CONCAT('%', :keyword, '%')) " +
           "OR LOWER(g.student.user.fullName) LIKE LOWER(CONCAT('%', :keyword, '%')) " +
           "OR LOWER(g.advisor.fullName) LIKE LOWER(CONCAT('%', :keyword, '%')))")
    Page<GuidanceAssignment> searchGuidance(@Param("guidanceType") String guidanceType,
                                            @Param("status") String status,
                                            @Param("academicYear") String academicYear,
                                            @Param("keyword") String keyword,
                                            Pageable pageable);

    @Query("SELECT COUNT(g) FROM GuidanceAssignment g WHERE g.guidanceType = :guidanceType AND (g.isDeleted = false OR g.isDeleted IS NULL)")
    long countByGuidanceType(@Param("guidanceType") String guidanceType);

    @Query("SELECT COUNT(g) FROM GuidanceAssignment g WHERE (g.isDeleted = false OR g.isDeleted IS NULL)")
    long countActiveGuidance();

    @Query("SELECT COUNT(g) FROM GuidanceAssignment g WHERE g.advisor.userId = :advisorId AND (g.isDeleted = false OR g.isDeleted IS NULL)")
    long countActiveGuidanceByAdvisor(@Param("advisorId") Integer advisorId);

    @Query("SELECT COUNT(g) FROM GuidanceAssignment g WHERE g.student.user.userId = :userId AND (g.isDeleted = false OR g.isDeleted IS NULL)")
    long countActiveGuidanceByStudentUserId(@Param("userId") Integer userId);
}
