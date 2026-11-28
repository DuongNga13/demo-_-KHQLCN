package com.example.final_web.hibernateDao;

import com.example.final_web.dao.ScientificPublicationCrudDao;
import com.example.final_web.entity.ScientificPublication;
import org.springframework.stereotype.Repository;

@Repository
public class ScientificPublicationHibernateDaoImpl extends BaseHibernateDaoImpl<ScientificPublication, Integer> implements ScientificPublicationCrudDao {

    public ScientificPublicationHibernateDaoImpl() {
        super(ScientificPublication.class);
    }
}