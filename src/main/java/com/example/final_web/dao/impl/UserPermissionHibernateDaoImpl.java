package com.example.final_web.dao.impl;

import com.example.final_web.dao.UserPermissionCrudDao;
import com.example.final_web.entity.UserPermission;
import com.example.final_web.hibernateDao.HibernateSortingPaginationDao;
import jakarta.persistence.EntityManager;
import org.springframework.stereotype.Repository;

@Repository
public class UserPermissionHibernateDaoImpl extends HibernateSortingPaginationDao<Integer, UserPermission> implements UserPermissionCrudDao {

    public UserPermissionHibernateDaoImpl(EntityManager entityManager) {
        super(UserPermission.class, entityManager);
    }
}
