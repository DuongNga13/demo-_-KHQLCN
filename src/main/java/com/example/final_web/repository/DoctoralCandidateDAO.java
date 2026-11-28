package com.example.final_web.repository;

import com.example.final_web.entity.DoctoralCandidate;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface DoctoralCandidateDAO extends JpaRepository<DoctoralCandidate, Integer> {

    @Query("SELECT CASE WHEN COUNT(d) > 0 THEN TRUE ELSE FALSE END FROM DoctoralCandidate d " +
           "WHERE d.candidateName = :candidateName AND d.dissertationTitle = :dissertationTitle AND (d.isDeleted = false OR d.isDeleted IS NULL)")
    boolean existsByNameAndDissertation(@Param("candidateName") String candidateName, @Param("dissertationTitle") String dissertationTitle);

    @Query("SELECT d FROM DoctoralCandidate d WHERE " +
           "(d.isDeleted = false OR d.isDeleted IS NULL) " +
           "AND (:keyword IS NULL OR LOWER(d.candidateName) LIKE LOWER(CONCAT('%', :keyword, '%')) " +
           "OR LOWER(d.dissertationTitle) LIKE LOWER(CONCAT('%', :keyword, '%')) " +
           "OR LOWER(d.advisorNames) LIKE LOWER(CONCAT('%', :keyword, '%'))) " +
           "AND (:cohort IS NULL OR d.academicYearCohort = :cohort) " +
           "AND (:status IS NULL OR d.researchStatus = :status) " +
           "AND (:dept IS NULL OR d.department = :dept)")
    Page<DoctoralCandidate> searchCandidates(@Param("keyword") String keyword,
                                             @Param("cohort") String cohort,
                                             @Param("status") String status,
                                             @Param("dept") String dept,
                                             Pageable pageable);
}
