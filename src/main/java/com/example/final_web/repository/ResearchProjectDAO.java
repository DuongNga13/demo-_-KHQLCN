package com.example.final_web.repository;

import com.example.final_web.entity.ResearchProject;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ResearchProjectDAO extends JpaRepository<ResearchProject, Integer> {

    @Query("SELECT p FROM ResearchProject p WHERE p.projectCode = :projectCode AND (p.isDeleted = false OR p.isDeleted IS NULL)")
    Optional<ResearchProject> findByProjectCode(@Param("projectCode") String projectCode);

    @Query("SELECT CASE WHEN COUNT(p) > 0 THEN TRUE ELSE FALSE END FROM ResearchProject p WHERE p.projectCode = :projectCode AND (p.isDeleted = false OR p.isDeleted IS NULL)")
    boolean existsByProjectCode(@Param("projectCode") String projectCode);

    @Query("SELECT p FROM ResearchProject p WHERE p.leadResearcher.userId = :userId AND (p.isDeleted = false OR p.isDeleted IS NULL)")
    List<ResearchProject> findByLeadResearcherUserId(@Param("userId") Integer userId);

    @Query("SELECT p FROM ResearchProject p WHERE " +
           "(p.isDeleted = false OR p.isDeleted IS NULL) " +
           "AND (:keyword IS NULL OR LOWER(p.projectTitle) LIKE LOWER(CONCAT('%', :keyword, '%')) " +
           "OR LOWER(p.projectCode) LIKE LOWER(CONCAT('%', :keyword, '%')) " +
           "OR LOWER(p.leadResearcher.fullName) LIKE LOWER(CONCAT('%', :keyword, '%'))) " +
           "AND (:researchField IS NULL OR p.researchField = :researchField) " +
           "AND (:projectType IS NULL OR p.projectType = :projectType) " +
           "AND (:status IS NULL OR p.status = :status) " +
           "AND (:hostingUnit IS NULL OR p.hostingUnit = :hostingUnit)")
    Page<ResearchProject> searchProjects(@Param("keyword") String keyword,
                                         @Param("researchField") String researchField,
                                         @Param("projectType") String projectType,
                                         @Param("status") String status,
                                         @Param("hostingUnit") String hostingUnit,
                                         Pageable pageable);

    @Query("SELECT p.researchField, COUNT(p) FROM ResearchProject p WHERE (p.isDeleted = false OR p.isDeleted IS NULL) GROUP BY p.researchField")
    List<Object[]> countProjectsByResearchField();

    @Query("SELECT COUNT(p) FROM ResearchProject p WHERE p.status = :status AND (p.isDeleted = false OR p.isDeleted IS NULL)")
    long countByStatus(@Param("status") String status);

    @Query("SELECT COUNT(p) FROM ResearchProject p WHERE (p.isDeleted = false OR p.isDeleted IS NULL)")
    long countActiveProjects();

    @Query("SELECT COUNT(p) FROM ResearchProject p WHERE p.leadResearcher.userId = :userId AND (p.isDeleted = false OR p.isDeleted IS NULL)")
    long countActiveProjectsByLeadResearcher(@Param("userId") Integer userId);
}
