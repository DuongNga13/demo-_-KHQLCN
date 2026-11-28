package com.example.final_web.hibernateDao;

import com.example.final_web.dao.PedagogicalCertificateCrudDao;
import com.example.final_web.entity.PedagogicalCertificate;
import org.springframework.stereotype.Repository;

@Repository
public class PedagogicalCertificateHibernateDaoImpl extends BaseHibernateDaoImpl<PedagogicalCertificate, Integer> implements PedagogicalCertificateCrudDao {

    public PedagogicalCertificateHibernateDaoImpl() {
        super(PedagogicalCertificate.class);
    }
}