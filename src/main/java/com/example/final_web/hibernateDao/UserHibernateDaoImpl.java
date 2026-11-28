package com.example.final_web.hibernateDao;

import com.example.final_web.dao.UserCrudDao;
import com.example.final_web.entity.User;
import org.springframework.stereotype.Repository;

@Repository
public class UserHibernateDaoImpl extends BaseHibernateDaoImpl<User, Integer> implements UserCrudDao {

    public UserHibernateDaoImpl() {
        super(User.class);
    }
}