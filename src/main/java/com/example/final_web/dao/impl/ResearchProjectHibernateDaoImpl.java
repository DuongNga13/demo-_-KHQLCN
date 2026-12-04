package com.example.final_web.dao.impl;

import com.example.final_web.dao.ResearchProjectCrudDao;
import com.example.final_web.entity.ResearchProject;
import com.example.final_web.hibernateDao.HibernateSortingPaginationDao;
import jakarta.persistence.EntityManager;
import org.springframework.stereotype.Repository;

@Repository
public class ResearchProjectHibernateDaoImpl extends HibernateSortingPaginationDao<Integer, ResearchProject> implements ResearchProjectCrudDao {

    public ResearchProjectHibernateDaoImpl(EntityManager entityManager) {
        super(ResearchProject.class, entityManager);
    }
}
