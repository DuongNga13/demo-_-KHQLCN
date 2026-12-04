package com.example.final_web.repository;

import com.example.final_web.entity.ConferenceRegistration;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ConferenceRegistrationDAO extends JpaRepository<ConferenceRegistration, Integer> {

    Optional<ConferenceRegistration> findByConferenceConferenceIdAndUserUserId(Integer conferenceId, Integer userId);

    List<ConferenceRegistration> findByUserUserId(Integer userId);
}
