package com.hrms.hrms_backend.service;

import com.hrms.hrms_backend.entity.Meeting;

import java.util.List;

public interface MeetingService {

    Meeting createMeeting(Meeting meeting);

    List<Meeting> getAllMeetings();

    List<Meeting> getMeetingsForUser(String email);

    Meeting assignUsers(String meetingId, List<Long> userIds);

    Meeting removeUser(String meetingId, Long userId);

    void deleteMeeting(String id);
}