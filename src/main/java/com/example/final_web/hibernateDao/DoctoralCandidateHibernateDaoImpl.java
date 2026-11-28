package com.example.final_web.hibernateDao;

import com.example.final_web.dao.DoctoralCandidateCrudDao;
import com.example.final_web.entity.DoctoralCandidate;
import org.springframework.stereotype.Repository;

@Repository
public class DoctoralCandidateHibernateDaoImpl extends BaseHibernateDaoImpl<DoctoralCandidate, Integer> implements DoctoralCandidateCrudDao {

    public DoctoralCandidateHibernateDaoImpl() {
        super(DoctoralCandidate.class);
    }
}