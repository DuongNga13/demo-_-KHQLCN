package com.example.final_web.hibernateDao;

import com.example.final_web.dao.GuidanceAssignmentCrudDao;
import com.example.final_web.entity.GuidanceAssignment;
import org.springframework.stereotype.Repository;

@Repository
public class GuidanceAssignmentHibernateDaoImpl extends BaseHibernateDaoImpl<GuidanceAssignment, Integer> implements GuidanceAssignmentCrudDao {

    public GuidanceAssignmentHibernateDaoImpl() {
        super(GuidanceAssignment.class);
    }
}