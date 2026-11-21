package com.example.final_web.DAO;

import com.example.final_web.Entity.PedagogicalCertificate;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PedagogicalCertificateRepository extends JpaRepository<PedagogicalCertificate, Integer> {

    @Query("SELECT c FROM PedagogicalCertificate c WHERE c.user.userId = :userId AND (c.isDeleted = false OR c.isDeleted IS NULL)")
    List<PedagogicalCertificate> findByUserUserId(@Param("userId") Integer userId);

    @Query("SELECT CASE WHEN COUNT(c) > 0 THEN TRUE ELSE FALSE END FROM PedagogicalCertificate c " +
           "WHERE c.lecturerName = :lecturerName AND c.major = :major AND (c.isDeleted = false OR c.isDeleted IS NULL)")
    boolean existsByLecturerNameAndMajor(@Param("lecturerName") String lecturerName, @Param("major") String major);

    @Query("SELECT c FROM PedagogicalCertificate c WHERE " +
           "(c.isDeleted = false OR c.isDeleted IS NULL) " +
           "AND (:keyword IS NULL OR LOWER(c.lecturerName) LIKE LOWER(CONCAT('%', :keyword, '%')) " +
           "OR LOWER(c.major) LIKE LOWER(CONCAT('%', :keyword, '%'))) " +
           "AND (:qualification IS NULL OR c.qualification = :qualification) " +
           "AND (:major IS NULL OR c.major = :major)")
    Page<PedagogicalCertificate> searchCertificates(@Param("keyword") String keyword,
                                                    @Param("qualification") String qualification,
                                                    @Param("major") String major,
                                                    Pageable pageable);
}
