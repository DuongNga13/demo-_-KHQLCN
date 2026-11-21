package com.example.final_web.HibernateDao;

import com.example.final_web.dto.ProjectFilterDTO;
import com.example.final_web.Entity.ResearchProject;
import org.springframework.data.domain.Page;

public interface CustomProjectDao {
    Page<ResearchProject> findProjectsByDynamicCriteria(ProjectFilterDTO filter);
}
