package com.example.final_web.dao.impl;

import com.example.final_web.dao.LecturerProfileCrudDao;
import com.example.final_web.entity.LecturerProfile;
import com.example.final_web.hibernateDao.HibernateSortingPaginationDao;
import jakarta.persistence.EntityManager;
import org.springframework.stereotype.Repository;

@Repository
public class LecturerProfileHibernateDaoImpl extends HibernateSortingPaginationDao<Integer, LecturerProfile> implements LecturerProfileCrudDao {

    public LecturerProfileHibernateDaoImpl(EntityManager entityManager) {
        super(LecturerProfile.class, entityManager);
    }
}
