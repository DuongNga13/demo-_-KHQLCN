package com.example.final_web.dao.impl;

import com.example.final_web.dao.NotificationCrudDao;
import com.example.final_web.entity.Notification;
import com.example.final_web.hibernateDao.HibernateSortingPaginationDao;
import jakarta.persistence.EntityManager;
import org.springframework.stereotype.Repository;

@Repository
public class NotificationHibernateDaoImpl extends HibernateSortingPaginationDao<Integer, Notification> implements NotificationCrudDao {

    public NotificationHibernateDaoImpl(EntityManager entityManager) {
        super(Notification.class, entityManager);
    }
}
