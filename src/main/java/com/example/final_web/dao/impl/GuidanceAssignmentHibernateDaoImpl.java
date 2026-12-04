package com.example.final_web.dao.impl;

import com.example.final_web.dao.GuidanceAssignmentCrudDao;
import com.example.final_web.entity.GuidanceAssignment;
import com.example.final_web.hibernateDao.HibernateSortingPaginationDao;
import jakarta.persistence.EntityManager;
import org.springframework.stereotype.Repository;

@Repository
public class GuidanceAssignmentHibernateDaoImpl extends HibernateSortingPaginationDao<Integer, GuidanceAssignment> implements GuidanceAssignmentCrudDao {

    public GuidanceAssignmentHibernateDaoImpl(EntityManager entityManager) {
        super(GuidanceAssignment.class, entityManager);
    }
}
