package com.example.final_web.dao.impl;

import com.example.final_web.dao.CourseCrudDao;
import com.example.final_web.entity.Course;
import com.example.final_web.hibernateDao.HibernateSortingPaginationDao;
import jakarta.persistence.EntityManager;
import org.springframework.stereotype.Repository;

@Repository
public class CourseHibernateDaoImpl extends HibernateSortingPaginationDao<String, Course> implements CourseCrudDao {

    public CourseHibernateDaoImpl(EntityManager entityManager) {
        super(Course.class, entityManager);
    }
}
