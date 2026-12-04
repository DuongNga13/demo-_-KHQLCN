package com.example.final_web.dao.impl;

import com.example.final_web.dao.ScientificPublicationCrudDao;
import com.example.final_web.entity.ScientificPublication;
import com.example.final_web.hibernateDao.HibernateSortingPaginationDao;
import jakarta.persistence.EntityManager;
import org.springframework.stereotype.Repository;

@Repository
public class ScientificPublicationHibernateDaoImpl extends HibernateSortingPaginationDao<Integer, ScientificPublication> implements ScientificPublicationCrudDao {

    public ScientificPublicationHibernateDaoImpl(EntityManager entityManager) {
        super(ScientificPublication.class, entityManager);
    }
}
