package com.example.final_web.dao;

import com.example.final_web.dto.ProjectFilterDTO;
import com.example.final_web.entity.ResearchProject;
import org.springframework.data.domain.Page;

public interface CustomProjectDao {
    Page<ResearchProject> findProjectsByDynamicCriteria(ProjectFilterDTO filter);
}
