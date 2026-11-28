package com.example.final_web.hibernateDao;

import com.example.final_web.dao.ResearchProjectCrudDao;
import com.example.final_web.entity.ResearchProject;
import org.springframework.stereotype.Repository;

@Repository
public class ResearchProjectHibernateDaoImpl extends BaseHibernateDaoImpl<ResearchProject, Integer> implements ResearchProjectCrudDao {

    public ResearchProjectHibernateDaoImpl() {
        super(ResearchProject.class);
    }
}