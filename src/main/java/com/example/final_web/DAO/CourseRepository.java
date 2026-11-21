package com.example.final_web.DAO;

import com.example.final_web.Entity.Course;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface CourseRepository extends JpaRepository<Course, String> {

    @Query("SELECT c FROM Course c WHERE " +
           "(c.isDeleted = false OR c.isDeleted IS NULL) " +
           "AND (:keyword IS NULL OR LOWER(c.courseName) LIKE LOWER(CONCAT('%', :keyword, '%')) " +
           "OR LOWER(c.courseCode) LIKE LOWER(CONCAT('%', :keyword, '%'))) " +
           "AND (:level IS NULL OR c.educationLevel = :level) " +
           "AND (:academicYear IS NULL OR c.academicYear = :academicYear)")
    Page<Course> searchCourses(@Param("keyword") String keyword,
                               @Param("level") String level,
                               @Param("academicYear") String academicYear,
                               Pageable pageable);

    @Query("SELECT COUNT(c) FROM Course c WHERE c.educationLevel = :educationLevel AND (c.isDeleted = false OR c.isDeleted IS NULL)")
    long countByEducationLevel(@Param("educationLevel") String educationLevel);

    @Query("SELECT COUNT(c) FROM Course c WHERE (c.isDeleted = false OR c.isDeleted IS NULL)")
    long countActiveCourses();
}
