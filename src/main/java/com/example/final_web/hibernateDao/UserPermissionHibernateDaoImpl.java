package com.example.final_web.hibernateDao;

import com.example.final_web.dao.UserPermissionCrudDao;
import com.example.final_web.entity.UserPermission;
import org.springframework.stereotype.Repository;

@Repository
public class UserPermissionHibernateDaoImpl extends BaseHibernateDaoImpl<UserPermission, Integer> implements UserPermissionCrudDao {

    public UserPermissionHibernateDaoImpl() {
        super(UserPermission.class);
    }
}