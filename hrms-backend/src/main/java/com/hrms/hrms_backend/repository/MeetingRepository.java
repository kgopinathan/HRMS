package com.hrms.hrms_backend.repository;

import com.hrms.hrms_backend.entity.Meeting;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;

public interface MeetingRepository extends JpaRepository<Meeting, String> {
    List<Meeting> findByAttendeeEmailsContaining(String email);
    List<Meeting> findByStartTimeBetween(LocalDateTime from, LocalDateTime to);
}