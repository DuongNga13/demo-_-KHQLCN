package com.example.final_web.service;

import com.example.final_web.common.PageResponse;
import com.example.final_web.dto.InternationalConferenceRequestDTO;
import com.example.final_web.dto.InternationalConferenceResponseDTO;

public interface InternationalConferenceService {
    PageResponse<InternationalConferenceResponseDTO> getConferences(String keyword, String academicYear, String field, String resolutionStatus, int page, int size);
    InternationalConferenceResponseDTO getConferenceById(Integer conferenceId);
    InternationalConferenceResponseDTO createConference(InternationalConferenceRequestDTO request);
    InternationalConferenceResponseDTO updateConference(Integer conferenceId, InternationalConferenceRequestDTO request);
    void deleteConference(Integer conferenceId);
}
