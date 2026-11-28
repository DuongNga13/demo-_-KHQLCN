package com.example.final_web.hibernateDao;

import com.example.final_web.dao.InternationalConferenceCrudDao;
import com.example.final_web.entity.InternationalConference;
import org.springframework.stereotype.Repository;

@Repository
public class InternationalConferenceHibernateDaoImpl extends BaseHibernateDaoImpl<InternationalConference, Integer> implements InternationalConferenceCrudDao {

    public InternationalConferenceHibernateDaoImpl() {
        super(InternationalConference.class);
    }
}