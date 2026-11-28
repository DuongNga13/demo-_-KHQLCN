package com.example.final_web.repository;

import com.example.final_web.entity.InternationalConference;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;

@Repository
public interface InternationalConferenceDAO extends JpaRepository<InternationalConference, Integer> {

    @Query("SELECT CASE WHEN COUNT(c) > 0 THEN TRUE ELSE FALSE END FROM InternationalConference c " +
           "WHERE c.conferenceName = :name AND c.startDate = :startDate AND (c.isDeleted = false OR c.isDeleted IS NULL)")
    boolean existsByNameAndStartDate(@Param("name") String name, @Param("startDate") LocalDate startDate);

    @Query("SELECT c FROM InternationalConference c WHERE " +
           "(c.isDeleted = false OR c.isDeleted IS NULL) " +
           "AND (:keyword IS NULL OR LOWER(c.conferenceName) LIKE LOWER(CONCAT('%', :keyword, '%')) " +
           "OR LOWER(c.location) LIKE LOWER(CONCAT('%', :keyword, '%')) " +
           "OR LOWER(c.field) LIKE LOWER(CONCAT('%', :keyword, '%'))) " +
           "AND (:academicYear IS NULL OR c.academicYear = :academicYear) " +
           "AND (:field IS NULL OR c.field = :field) " +
           "AND (:resolutionStatus IS NULL OR c.resolutionStatus = :resolutionStatus)")
    Page<InternationalConference> searchConferences(@Param("keyword") String keyword,
                                                    @Param("academicYear") String academicYear,
                                                    @Param("field") String field,
                                                    @Param("resolutionStatus") String resolutionStatus,
                                                    Pageable pageable);

    @Query("SELECT COUNT(c) FROM InternationalConference c WHERE c.startDate >= :date AND (c.isDeleted = false OR c.isDeleted IS NULL)")
    long countByStartDateAfter(@Param("date") LocalDate date);

    @Query("SELECT COUNT(c) FROM InternationalConference c WHERE (c.isDeleted = false OR c.isDeleted IS NULL)")
    long countActiveConferences();
}
