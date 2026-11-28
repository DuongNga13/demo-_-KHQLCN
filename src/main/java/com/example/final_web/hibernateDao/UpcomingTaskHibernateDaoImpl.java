package com.example.final_web.hibernateDao;

import com.example.final_web.dao.UpcomingTaskCrudDao;
import com.example.final_web.entity.UpcomingTask;
import org.springframework.stereotype.Repository;

@Repository
public class UpcomingTaskHibernateDaoImpl extends BaseHibernateDaoImpl<UpcomingTask, Integer> implements UpcomingTaskCrudDao {

    public UpcomingTaskHibernateDaoImpl() {
        super(UpcomingTask.class);
    }
}