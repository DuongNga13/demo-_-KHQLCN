package com.example.final_web.repository;

import com.example.final_web.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserDAO extends JpaRepository<User, Integer> {

    @Query("SELECT u FROM User u WHERE u.username = :username AND (u.isDeleted = false OR u.isDeleted IS NULL)")
    Optional<User> findByUsername(@Param("username") String username);

    @Query("SELECT u FROM User u WHERE u.email = :email AND (u.isDeleted = false OR u.isDeleted IS NULL)")
    Optional<User> findByEmail(@Param("email") String email);

    @Query("SELECT CASE WHEN COUNT(u) > 0 THEN TRUE ELSE FALSE END FROM User u WHERE u.username = :username AND (u.isDeleted = false OR u.isDeleted IS NULL)")
    boolean existsByUsername(@Param("username") String username);

    @Query("SELECT CASE WHEN COUNT(u) > 0 THEN TRUE ELSE FALSE END FROM User u WHERE u.email = :email AND (u.isDeleted = false OR u.isDeleted IS NULL)")
    boolean existsByEmail(@Param("email") String email);

    @Query("SELECT u FROM User u WHERE u.username = :username AND u.phoneNumber = :phoneNumber AND (u.isDeleted = false OR u.isDeleted IS NULL)")
    Optional<User> findByUsernameAndPhoneNumber(@Param("username") String username, @Param("phoneNumber") String phoneNumber);

    @Query("SELECT u FROM User u WHERE " +
           "(u.isDeleted = false OR u.isDeleted IS NULL) " +
           "AND (:keyword IS NULL OR LOWER(u.fullName) LIKE LOWER(CONCAT('%', :keyword, '%')) " +
           "OR LOWER(u.email) LIKE LOWER(CONCAT('%', :keyword, '%')) " +
           "OR LOWER(u.identifierCode) LIKE LOWER(CONCAT('%', :keyword, '%'))) " +
           "AND (:department IS NULL OR u.department = :department) " +
           "AND (:role IS NULL OR u.role = :role) " +
           "AND (:status IS NULL OR u.status = :status)")
    Page<User> searchUsers(@Param("keyword") String keyword,
                           @Param("department") String department,
                           @Param("role") String role,
                           @Param("status") String status,
                           Pageable pageable);

    @Query("SELECT COUNT(u) FROM User u WHERE u.status = :status AND (u.isDeleted = false OR u.isDeleted IS NULL)")
    long countByStatus(@Param("status") String status);

    @Query("SELECT COUNT(u) FROM User u WHERE (u.isDeleted = false OR u.isDeleted IS NULL)")
    long countActiveNotDeletedUsers();
}
