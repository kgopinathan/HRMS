package com.hrms.hrms_backend.service;

import com.hrms.hrms_backend.dto.MeetingRequest;
import com.hrms.hrms_backend.dto.MeetingResponse;

import java.util.List;

public interface GoogleMeetService {
    MeetingResponse scheduleMeeting(MeetingRequest request);

    MeetingResponse getMeetingById(String meetingId);

    List<MeetingResponse> getAllMeetings();

    List<MeetingResponse> getMeetingsByEmployee(String employeeEmail);

    MeetingResponse updateMeeting(String meetingId, MeetingRequest request);

    void cancelMeeting(String meetingId);

    MeetingResponse updateAttendees(String meetingId, List<String> employeeEmails);
}
