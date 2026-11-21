package com.example.final_web.HibernateDao;

import com.example.final_web.Entity.GuidanceAssignment;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface CustomGuidanceDao {
    Page<GuidanceAssignment> searchThesisGuidance(String guidanceType, String academicYear, String status, String keyword, Pageable pageable);
}
