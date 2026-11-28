package com.example.final_web.repository;

import com.example.final_web.entity.UserPermission;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface UserPermissionDAO extends JpaRepository<UserPermission, Integer> {
    List<UserPermission> findByUserId(Integer userId);
    void deleteByUserId(Integer userId);
}
