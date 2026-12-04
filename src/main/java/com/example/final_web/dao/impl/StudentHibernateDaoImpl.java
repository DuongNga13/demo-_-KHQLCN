package com.example.final_web.dao.impl;

import com.example.final_web.dao.StudentCrudDao;
import com.example.final_web.entity.Student;
import com.example.final_web.hibernateDao.HibernateSortingPaginationDao;
import jakarta.persistence.EntityManager;
import org.springframework.stereotype.Repository;

@Repository
public class StudentHibernateDaoImpl extends HibernateSortingPaginationDao<String, Student> implements StudentCrudDao {

    public StudentHibernateDaoImpl(EntityManager entityManager) {
        super(Student.class, entityManager);
    }
}
