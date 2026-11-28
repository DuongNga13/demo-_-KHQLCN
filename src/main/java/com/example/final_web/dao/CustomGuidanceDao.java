package com.example.final_web.dao;

import com.example.final_web.entity.GuidanceAssignment;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface CustomGuidanceDao {
    Page<GuidanceAssignment> searchThesisGuidance(String guidanceType, String academicYear, String status, String keyword, Pageable pageable);
}
