package com.example.final_web.DAO;

import com.example.final_web.Entity.Student;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface StudentRepository extends JpaRepository<Student, String> {

    @Query("SELECT s FROM Student s WHERE s.user.userId = :userId AND (s.isDeleted = false OR s.isDeleted IS NULL)")
    Optional<Student> findByUserId(@Param("userId") Integer userId);

    @Query("SELECT s FROM Student s WHERE " +
           "(s.isDeleted = false OR s.isDeleted IS NULL) " +
           "AND (:keyword IS NULL OR LOWER(s.studentCode) LIKE LOWER(CONCAT('%', :keyword, '%')) " +
           "OR LOWER(s.user.fullName) LIKE LOWER(CONCAT('%', :keyword, '%')) " +
           "OR LOWER(s.className) LIKE LOWER(CONCAT('%', :keyword, '%'))) " +
           "AND (:className IS NULL OR s.className = :className) " +
           "AND (:cohort IS NULL OR s.cohort = :cohort)")
    Page<Student> searchStudents(@Param("keyword") String keyword,
                                 @Param("className") String className,
                                 @Param("cohort") String cohort,
                                 Pageable pageable);
}
