package com.hrms.hrms_backend.service.impl;

import com.hrms.hrms_backend.entity.Meeting;
import com.hrms.hrms_backend.entity.User;
import com.hrms.hrms_backend.repository.MeetingRepository;
import com.hrms.hrms_backend.repository.UserRepository;
import com.hrms.hrms_backend.service.MeetingService;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class MeetingServiceImpl implements MeetingService {

    @Autowired
    private MeetingRepository meetingRepository;

    @Autowired
    private UserRepository userRepository;

    @Override
    public Meeting createMeeting(Meeting meeting) {
        return meetingRepository.save(meeting);
    }

    @Override
    public List<Meeting> getAllMeetings() {
        return meetingRepository.findAll();
    }

    @Override
    public List<Meeting> getMeetingsForUser(String email) {

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        return meetingRepository.findAll()
                .stream()
                .filter(m -> m.getUsers() != null && m.getUsers().contains(user))
                .toList();
    }

    @Override
    public Meeting assignUsers(String meetingId, List<Long> userIds) {

        Meeting meeting = meetingRepository.findById(meetingId)
                .orElseThrow(() -> new RuntimeException("Meeting not found"));

        List<User> users = userRepository.findAllById(userIds);

        if (meeting.getUsers() == null) {
            meeting.setUsers(new ArrayList<>());
        }

        for (User user : users) {
            if (!meeting.getUsers().contains(user)) {
                meeting.getUsers().add(user);
            }
        }

        return meetingRepository.save(meeting);
    }

    @Override
    public Meeting removeUser(String meetingId, Long userId) {

        Meeting meeting = meetingRepository.findById(meetingId)
                .orElseThrow(() -> new RuntimeException("Meeting not found"));

        if (meeting.getUsers() != null) {
            meeting.getUsers().removeIf(user -> user.getId().equals(userId));
        }

        return meetingRepository.save(meeting);
    }


    @Override
    @Transactional
    public void deleteMeeting(String id) {

        Meeting meeting = meetingRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Meeting not found"));

        // IMPORTANT: clear relationships
        if (meeting.getUsers() != null) {
            meeting.getUsers().clear();
        }

        meetingRepository.saveAndFlush(meeting); // update join table

        meetingRepository.delete(meeting); // now safe
    }
}