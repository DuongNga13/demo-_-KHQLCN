package com.example.final_web.repository;

import com.example.final_web.entity.LecturerProfile;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface LecturerProfileDAO extends JpaRepository<LecturerProfile, Integer> {

    @Query("SELECT lp FROM LecturerProfile lp WHERE lp.user.userId = :userId AND (lp.isDeleted = false OR lp.isDeleted IS NULL)")
    Optional<LecturerProfile> findByUserId(@Param("userId") Integer userId);

    @Query("SELECT lp FROM LecturerProfile lp WHERE " +
           "(lp.isDeleted = false OR lp.isDeleted IS NULL) " +
           "AND (:keyword IS NULL OR LOWER(lp.user.fullName) LIKE LOWER(CONCAT('%', :keyword, '%')) " +
           "OR LOWER(lp.academicTitle) LIKE LOWER(CONCAT('%', :keyword, '%'))) " +
           "AND (:title IS NULL OR lp.academicTitle = :title)")
    Page<LecturerProfile> searchProfiles(@Param("keyword") String keyword,
                                         @Param("title") String title,
                                         Pageable pageable);
}
