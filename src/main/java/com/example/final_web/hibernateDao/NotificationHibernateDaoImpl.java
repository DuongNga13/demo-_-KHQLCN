package com.example.final_web.hibernateDao;

import com.example.final_web.dao.NotificationCrudDao;
import com.example.final_web.entity.Notification;
import org.springframework.stereotype.Repository;

@Repository
public class NotificationHibernateDaoImpl extends BaseHibernateDaoImpl<Notification, Integer> implements NotificationCrudDao {

    public NotificationHibernateDaoImpl() {
        super(Notification.class);
    }
}