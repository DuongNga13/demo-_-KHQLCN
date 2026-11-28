package com.example.final_web.hibernateDao;

import com.example.final_web.dao.LecturerProfileCrudDao;
import com.example.final_web.entity.LecturerProfile;
import org.springframework.stereotype.Repository;

@Repository
public class LecturerProfileHibernateDaoImpl extends BaseHibernateDaoImpl<LecturerProfile, Integer> implements LecturerProfileCrudDao {

    public LecturerProfileHibernateDaoImpl() {
        super(LecturerProfile.class);
    }
}