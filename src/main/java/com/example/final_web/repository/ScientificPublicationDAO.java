package com.example.final_web.repository;

import com.example.final_web.entity.ScientificPublication;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ScientificPublicationDAO extends JpaRepository<ScientificPublication, Integer> {

    @Query("SELECT CASE WHEN COUNT(p) > 0 THEN TRUE ELSE FALSE END FROM ScientificPublication p " +
           "WHERE p.title = :title AND (p.isDeleted = false OR p.isDeleted IS NULL)")
    boolean existsByTitle(@Param("title") String title);

    @Query("SELECT p FROM ScientificPublication p WHERE " +
           "(p.isDeleted = false OR p.isDeleted IS NULL) " +
           "AND (:keyword IS NULL OR LOWER(p.title) LIKE LOWER(CONCAT('%', :keyword, '%')) " +
           "OR LOWER(p.authorNames) LIKE LOWER(CONCAT('%', :keyword, '%')) " +
           "OR LOWER(p.internationalStandardCode) LIKE LOWER(CONCAT('%', :keyword, '%'))) " +
           "AND (:semesterYear IS NULL OR p.semesterYear = :semesterYear) " +
           "AND (:type IS NULL OR p.journalConferenceType = :type) " +
           "AND (:discipline IS NULL OR p.academicDiscipline = :discipline)")
    Page<ScientificPublication> searchPublications(@Param("keyword") String keyword,
                                                   @Param("semesterYear") String semesterYear,
                                                   @Param("type") String type,
                                                   @Param("discipline") String discipline,
                                                   Pageable pageable);

    @Query("SELECT COUNT(p) FROM ScientificPublication p WHERE p.journalConferenceType = :journalConferenceType AND (p.isDeleted = false OR p.isDeleted IS NULL)")
    long countByJournalConferenceType(@Param("journalConferenceType") String journalConferenceType);

    @Query("SELECT COUNT(p) FROM ScientificPublication p WHERE (p.isDeleted = false OR p.isDeleted IS NULL)")
    long countActivePublications();

    @Query("SELECT p.semesterYear, p.journalConferenceType, COUNT(p) " +
           "FROM ScientificPublication p " +
           "WHERE (p.isDeleted = false OR p.isDeleted IS NULL) " +
           "GROUP BY p.semesterYear, p.journalConferenceType")
    List<Object[]> countPublicationsBySemesterAndType();

    @Query("SELECT COUNT(p) FROM ScientificPublication p " +
           "LEFT JOIN p.researchProject rp " +
           "WHERE (p.isDeleted = false OR p.isDeleted IS NULL) " +
           "AND (rp.leadResearcher.userId = :userId " +
           "OR (:authorName IS NOT NULL AND LOWER(p.authorNames) LIKE LOWER(CONCAT('%', :authorName, '%'))))")
    long countActivePublicationsForUser(@Param("userId") Integer userId, @Param("authorName") String authorName);

    @Query("SELECT COUNT(p) FROM ScientificPublication p " +
           "LEFT JOIN p.researchProject rp " +
           "WHERE (p.isDeleted = false OR p.isDeleted IS NULL) " +
           "AND p.journalConferenceType IN ('Tạp chí quốc tế', 'Hội thảo quốc tế') " +
           "AND (rp.leadResearcher.userId = :userId " +
           "OR (:authorName IS NOT NULL AND LOWER(p.authorNames) LIKE LOWER(CONCAT('%', :authorName, '%'))))")
    long countInternationalPublicationsForUser(@Param("userId") Integer userId, @Param("authorName") String authorName);
}
