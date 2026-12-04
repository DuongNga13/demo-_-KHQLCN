package com.example.final_web.dao.impl;

import com.example.final_web.dao.InternationalConferenceCrudDao;
import com.example.final_web.entity.InternationalConference;
import com.example.final_web.hibernateDao.HibernateSortingPaginationDao;
import jakarta.persistence.EntityManager;
import org.springframework.stereotype.Repository;

@Repository
public class InternationalConferenceHibernateDaoImpl extends HibernateSortingPaginationDao<Integer, InternationalConference> implements InternationalConferenceCrudDao {

    public InternationalConferenceHibernateDaoImpl(EntityManager entityManager) {
        super(InternationalConference.class, entityManager);
    }
}
