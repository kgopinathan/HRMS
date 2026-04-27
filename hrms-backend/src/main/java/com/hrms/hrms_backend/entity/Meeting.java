package com.hrms.hrms_backend.entity;

import jakarta.persistence.*;
import lombok.Data;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Data
public class Meeting {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    private String title;
    private String description;


    private String date;
    private String meetingLink;


    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private String googleEventId;
    private String googleMeetLink;
    private String timeZone;

    @ElementCollection
    @CollectionTable(name = "meeting_attendees",
            joinColumns = @JoinColumn(name = "meeting_id"))
    @Column(name = "email")
    private List<String> attendeeEmails;

    @ManyToMany
    @JoinTable(
            name = "meeting_users",
            joinColumns = @JoinColumn(name = "meeting_id"),
            inverseJoinColumns = @JoinColumn(name = "user_id")
    )
    private List<User> users = new ArrayList<>();

    @CreationTimestamp
    private LocalDateTime createdAt;
}