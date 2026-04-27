package com.hrms.hrms_backend.controller;

import com.hrms.hrms_backend.dto.AssignUsersRequest;
import com.hrms.hrms_backend.dto.MeetingRequest;
import com.hrms.hrms_backend.dto.MeetingResponse;
import com.hrms.hrms_backend.dto.RemoveUserRequest;
import com.hrms.hrms_backend.entity.Meeting;
import com.hrms.hrms_backend.service.GoogleMeetService;
import com.hrms.hrms_backend.service.MeetingService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/meetings")
@RequiredArgsConstructor
public class MeetingController {

    private final GoogleMeetService googleMeetService;

    // HR schedules a meeting and assigns employees
    @PostMapping("/schedule")
    public ResponseEntity<MeetingResponse> scheduleMeeting(
            @RequestBody @Valid MeetingRequest request) {
        MeetingResponse response = googleMeetService.scheduleMeeting(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    // Get all scheduled meetings (for HR dashboard list)
    @GetMapping("/all")
    public ResponseEntity<List<MeetingResponse>> getAllMeetings() {
        return ResponseEntity.ok(googleMeetService.getAllMeetings());
    }

    // Get a specific meeting
    @GetMapping("/{meetingId}")
    public ResponseEntity<MeetingResponse> getMeeting(
            @PathVariable String meetingId) {
        return ResponseEntity.ok(googleMeetService.getMeetingById(meetingId));
    }

    // Get all meetings for an employee
    @GetMapping("/employee/{email}")
    public ResponseEntity<List<MeetingResponse>> getMeetingsByEmployee(
            @PathVariable String email) {
        return ResponseEntity.ok(googleMeetService.getMeetingsByEmployee(email));
    }

    // HR updates a meeting
    @PutMapping("/{meetingId}")
    public ResponseEntity<MeetingResponse> updateMeeting(
            @PathVariable String meetingId,
            @RequestBody @Valid MeetingRequest request) {
        return ResponseEntity.ok(googleMeetService.updateMeeting(meetingId, request));
    }

    // HR cancels a meeting
    @DeleteMapping("/{meetingId}")
    public ResponseEntity<Void> cancelMeeting(@PathVariable String meetingId) {
        googleMeetService.cancelMeeting(meetingId);
        return ResponseEntity.noContent().build();
    }

    // HR updates attendee list on an existing meeting
    @PatchMapping("/{meetingId}/attendees")
    public ResponseEntity<MeetingResponse> updateAttendees(
            @PathVariable String meetingId,
            @RequestBody List<String> employeeEmails) {
        return ResponseEntity.ok(googleMeetService.updateAttendees(meetingId, employeeEmails));
    }
}