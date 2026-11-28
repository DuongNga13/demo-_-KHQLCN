package com.example.final_web.hibernateDao;

import com.example.final_web.dao.CourseCrudDao;
import com.example.final_web.entity.Course;
import org.springframework.stereotype.Repository;

@Repository
public class CourseHibernateDaoImpl extends BaseHibernateDaoImpl<Course, String> implements CourseCrudDao {

    public CourseHibernateDaoImpl() {
        super(Course.class);
    }
}