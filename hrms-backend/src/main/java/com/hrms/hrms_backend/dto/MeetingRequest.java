package com.hrms.hrms_backend.dto;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;
@Data
public class MeetingRequest {
    private String title;
    private String description;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private List<String> employeeEmails;
    private String timeZone;


}