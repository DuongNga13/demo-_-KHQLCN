package com.example.final_web.dao.impl;

import com.example.final_web.dao.DoctoralCandidateCrudDao;
import com.example.final_web.entity.DoctoralCandidate;
import com.example.final_web.hibernateDao.HibernateSortingPaginationDao;
import jakarta.persistence.EntityManager;
import org.springframework.stereotype.Repository;

@Repository
public class DoctoralCandidateHibernateDaoImpl extends HibernateSortingPaginationDao<Integer, DoctoralCandidate> implements DoctoralCandidateCrudDao {

    public DoctoralCandidateHibernateDaoImpl(EntityManager entityManager) {
        super(DoctoralCandidate.class, entityManager);
    }
}
