package com.example.final_web.dao.impl;

import com.example.final_web.dao.PedagogicalCertificateCrudDao;
import com.example.final_web.entity.PedagogicalCertificate;
import com.example.final_web.hibernateDao.HibernateSortingPaginationDao;
import jakarta.persistence.EntityManager;
import org.springframework.stereotype.Repository;

@Repository
public class PedagogicalCertificateHibernateDaoImpl extends HibernateSortingPaginationDao<Integer, PedagogicalCertificate> implements PedagogicalCertificateCrudDao {

    public PedagogicalCertificateHibernateDaoImpl(EntityManager entityManager) {
        super(PedagogicalCertificate.class, entityManager);
    }
}
