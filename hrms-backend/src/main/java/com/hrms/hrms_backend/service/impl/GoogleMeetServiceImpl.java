package com.hrms.hrms_backend.service.impl;

import com.google.api.client.util.DateTime;
import com.google.api.services.calendar.Calendar;
import com.google.api.services.calendar.model.ConferenceData;
import com.google.api.services.calendar.model.ConferenceSolutionKey;
import com.google.api.services.calendar.model.CreateConferenceRequest;
import com.google.api.services.calendar.model.Event;
import com.google.api.services.calendar.model.EventAttendee;
import com.google.api.services.calendar.model.EventDateTime;
import com.hrms.hrms_backend.dto.MeetingRequest;
import com.hrms.hrms_backend.dto.MeetingResponse;
import com.hrms.hrms_backend.entity.Meeting;
import com.hrms.hrms_backend.repository.MeetingRepository;
import com.hrms.hrms_backend.service.GoogleMeetService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class GoogleMeetServiceImpl implements GoogleMeetService {

    private final Calendar googleCalendarService;
    private final MeetingRepository meetingRepository;
    private final JavaMailSender mailSender;

    @Override
    public MeetingResponse scheduleMeeting(MeetingRequest request) {
        try {
            Event event = buildGoogleCalendarEvent(request);

            Event createdEvent = googleCalendarService.events()
                    .insert("primary", event)
                    .setConferenceDataVersion(1)
                    .execute();

            String meetLink = createdEvent.getHangoutLink();
            log.info("Google Meet created: {}", meetLink);

            Meeting entity = new Meeting();
            entity.setTitle(request.getTitle());
            entity.setDescription(request.getDescription());
            entity.setStartTime(request.getStartTime());
            entity.setEndTime(request.getEndTime());
            entity.setGoogleEventId(createdEvent.getId());
            entity.setGoogleMeetLink(meetLink);
            entity.setTimeZone(request.getTimeZone());
            entity.setAttendeeEmails(request.getEmployeeEmails());
            Meeting saved = meetingRepository.save(entity);

            sendMeetLinkToEmployees(request, meetLink);

            return toResponseDTO(saved);

        } catch (IOException e) {
            log.error("Failed to create Google Meet event", e);
            throw new RuntimeException("Failed to schedule meeting: " + e.getMessage());
        }
    }

    @Override
    public MeetingResponse getMeetingById(String meetingId) {
        Meeting entity = meetingRepository.findById(meetingId)
                .orElseThrow(() -> new RuntimeException("Meeting not found: " + meetingId));
        return toResponseDTO(entity);
    }

    @Override
    public List<MeetingResponse> getAllMeetings() {
        return meetingRepository.findAll()
                .stream()
                .map(this::toResponseDTO)
                .collect(Collectors.toList());
    }

    @Override
    public List<MeetingResponse> getMeetingsByEmployee(String employeeEmail) {
        return meetingRepository
                .findByAttendeeEmailsContaining(employeeEmail)
                .stream()
                .map(this::toResponseDTO)
                .collect(Collectors.toList());
    }

    @Override
    public MeetingResponse updateMeeting(String meetingId, MeetingRequest request) {
        try {
            Meeting entity = meetingRepository.findById(meetingId)
                    .orElseThrow(() -> new RuntimeException("Meeting not found: " + meetingId));

            Event updatedEvent = buildGoogleCalendarEvent(request);
            googleCalendarService.events()
                    .update("primary", entity.getGoogleEventId(), updatedEvent)
                    .setConferenceDataVersion(1)
                    .execute();

            entity.setTitle(request.getTitle());
            entity.setDescription(request.getDescription());
            entity.setStartTime(request.getStartTime());
            entity.setEndTime(request.getEndTime());
            entity.setAttendeeEmails(request.getEmployeeEmails());
            Meeting saved = meetingRepository.save(entity);

            return toResponseDTO(saved);

        } catch (IOException e) {
            throw new RuntimeException("Failed to update meeting: " + e.getMessage());
        }
    }

    @Override
    public MeetingResponse updateAttendees(String meetingId, List<String> employeeEmails) {
        Meeting entity = meetingRepository.findById(meetingId)
                .orElseThrow(() -> new RuntimeException("Meeting not found: " + meetingId));

        entity.setAttendeeEmails(employeeEmails);
        Meeting saved = meetingRepository.save(entity);

        // Send email invite to newly added employees
        List<String> existing = entity.getAttendeeEmails() != null ? entity.getAttendeeEmails() : List.of();
        employeeEmails.stream()
                .filter(email -> !existing.contains(email))
                .forEach(email -> {
                    try {
                        SimpleMailMessage message = new SimpleMailMessage();
                        message.setTo(email);
                        message.setSubject("Meeting Invitation: " + entity.getTitle());
                        message.setText(
                                "You have been added to a meeting.\n\n" +
                                "Title: " + entity.getTitle() + "\n" +
                                "Start: " + entity.getStartTime() + "\n" +
                                "End: " + entity.getEndTime() + "\n\n" +
                                "Google Meet Link: " + entity.getGoogleMeetLink() + "\n\n" +
                                "Please join on time."
                        );
                        mailSender.send(message);
                        log.info("Invite sent to new attendee: {}", email);
                    } catch (Exception e) {
                        log.error("Failed to send email to {}: {}", email, e.getMessage());
                    }
                });

        return toResponseDTO(saved);
    }

    @Override
    public void cancelMeeting(String meetingId) {
        try {
            Meeting entity = meetingRepository.findById(meetingId)
                    .orElseThrow(() -> new RuntimeException("Meeting not found: " + meetingId));

            googleCalendarService.events()
                    .delete("primary", entity.getGoogleEventId())
                    .execute();

            meetingRepository.deleteById(meetingId);
            log.info("Meeting cancelled: {}", meetingId);

        } catch (IOException e) {
            throw new RuntimeException("Failed to cancel meeting: " + e.getMessage());
        }
    }

    //  Private helpers

    private Event buildGoogleCalendarEvent(MeetingRequest request) {
        Event event = new Event()
                .setSummary(request.getTitle())
                .setDescription(request.getDescription());

        ConferenceSolutionKey solutionKey = new ConferenceSolutionKey()
                .setType("hangoutsMeet");

        CreateConferenceRequest conferenceRequest = new CreateConferenceRequest()
                .setRequestId(UUID.randomUUID().toString())
                .setConferenceSolutionKey(solutionKey);

        ConferenceData conferenceData = new ConferenceData()
                .setCreateRequest(conferenceRequest);

        event.setConferenceData(conferenceData);
        String timeZone = request.getTimeZone() != null ? request.getTimeZone() : "Asia/Kolkata";

        EventDateTime start = new EventDateTime()
                .setDateTime(toGoogleDateTime(request.getStartTime()))
                .setTimeZone(timeZone);

        EventDateTime end = new EventDateTime()
                .setDateTime(toGoogleDateTime(request.getEndTime()))
                .setTimeZone(timeZone);

        event.setStart(start);
        event.setEnd(end);

        List<EventAttendee> attendees = request.getEmployeeEmails().stream()
                .map(email -> new EventAttendee().setEmail(email))
                .collect(Collectors.toList());
        event.setAttendees(attendees);
        event.setGuestsCanSeeOtherGuests(true);

        return event;
    }

    private void sendMeetLinkToEmployees(MeetingRequest request, String meetLink) {
        request.getEmployeeEmails().forEach(email -> {
            try {
                SimpleMailMessage message = new SimpleMailMessage();
                message.setTo(email);
                message.setSubject("Meeting Invitation: " + request.getTitle());
                message.setText(
                        "You have been invited to a meeting.\n\n" +
                                "Title: " + request.getTitle() + "\n" +
                                "Description: " + request.getDescription() + "\n" +
                                "Start: " + request.getStartTime() + "\n" +
                                "End: " + request.getEndTime() + "\n\n" +
                                "Google Meet Link: " + meetLink + "\n\n" +
                                "Please join on time."
                );
                mailSender.send(message);
                log.info("Meet link sent to: {}", email);
            } catch (Exception e) {
                log.error("Failed to send email to {}: {}", email, e.getMessage());
            }
        });
    }

    private DateTime toGoogleDateTime(LocalDateTime localDateTime) {
        return new DateTime(
                localDateTime.atZone(ZoneId.systemDefault())
                        .toInstant().toEpochMilli()
        );
    }

    private MeetingResponse toResponseDTO(Meeting entity) {
        return MeetingResponse.builder()
                .meetingId(entity.getId())
                .title(entity.getTitle())
                .googleMeetLink(entity.getGoogleMeetLink())
                .googleEventId(entity.getGoogleEventId())
                .startTime(entity.getStartTime())
                .endTime(entity.getEndTime())
                .invitedEmployees(entity.getAttendeeEmails())
                .build();
    }
}