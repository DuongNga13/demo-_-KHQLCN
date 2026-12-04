package com.example.final_web.dao.impl;

import com.example.final_web.dao.UserCrudDao;
import com.example.final_web.entity.User;
import com.example.final_web.hibernateDao.HibernateSortingPaginationDao;
import jakarta.persistence.EntityManager;
import org.springframework.stereotype.Repository;

@Repository
public class UserHibernateDaoImpl extends HibernateSortingPaginationDao<Integer, User> implements UserCrudDao {

    public UserHibernateDaoImpl(EntityManager entityManager) {
        super(User.class, entityManager);
    }
}
