package com.example.final_web.hibernateDao;

import com.example.final_web.dao.StudentCrudDao;
import com.example.final_web.entity.Student;
import org.springframework.stereotype.Repository;

@Repository
public class StudentHibernateDaoImpl extends BaseHibernateDaoImpl<Student, String> implements StudentCrudDao {

    public StudentHibernateDaoImpl() {
        super(Student.class);
    }
}