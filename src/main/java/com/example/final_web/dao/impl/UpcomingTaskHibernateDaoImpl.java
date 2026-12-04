package com.example.final_web.dao.impl;

import com.example.final_web.dao.UpcomingTaskCrudDao;
import com.example.final_web.entity.UpcomingTask;
import com.example.final_web.hibernateDao.HibernateSortingPaginationDao;
import jakarta.persistence.EntityManager;
import org.springframework.stereotype.Repository;

@Repository
public class UpcomingTaskHibernateDaoImpl extends HibernateSortingPaginationDao<Integer, UpcomingTask> implements UpcomingTaskCrudDao {

    public UpcomingTaskHibernateDaoImpl(EntityManager entityManager) {
        super(UpcomingTask.class, entityManager);
    }
}
