package com.hrms.hrms_backend.dto;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
public class MeetingResponse {
    private String meetingId;
    private String title;
    private String googleMeetLink;
    private String googleEventId;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private List<String> invitedEmployees;
}
