package com.example.final_web.service;

import com.example.final_web.dto.InternationalConferenceRequestDTO;
import com.example.final_web.dto.InternationalConferenceResponseDTO;
import com.example.final_web.dto.PageResponse;

public interface InternationalConferenceService {
    PageResponse<InternationalConferenceResponseDTO> getConferences(String keyword, String academicYear, String field, String resolutionStatus, Integer userId, int page, int size);
    InternationalConferenceResponseDTO getConferenceById(Integer conferenceId, Integer userId);
    InternationalConferenceResponseDTO createConference(InternationalConferenceRequestDTO request);
    InternationalConferenceResponseDTO updateConference(Integer conferenceId, InternationalConferenceRequestDTO request);
    void deleteConference(Integer conferenceId);
    InternationalConferenceResponseDTO registerConference(Integer conferenceId, Integer userId, String status);
}
