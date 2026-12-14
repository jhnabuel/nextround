package com.nextround.nextroundapi.entity;


import com.nextround.nextroundapi.enums.StageStatus;
import com.nextround.nextroundapi.enums.StageType;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.Instant;
import java.util.UUID;

@Setter
@Getter
@Entity
@NoArgsConstructor
@Table(name = "interview_stages")
public class InterviewStage {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "job_application_id", nullable = false)
    private JobApplication jobApplication;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private StageType stageType;

    @Column(length = 100)
    private String label;

    private Instant scheduledAt;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private StageStatus status = StageStatus.SCHEDULED;

    @Column(length = 500)
    private String meetingLink;

    @Column(columnDefinition = "TEXT")
    private String feedback;

    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private Instant createdAt;

    @UpdateTimestamp
    @Column(nullable = false)
    private Instant updatedAt;


    public InterviewStage(User user, JobApplication jobApplication, StageType stageType,
                          String label, Instant scheduledAt, StageStatus status,
                          String meetingLink, String feedback) {
        this.user = user;
        this.jobApplication = jobApplication;
        this.stageType = stageType;
        this.label = label;
        this.scheduledAt = scheduledAt;
        this.status = status != null ? status : StageStatus.SCHEDULED;
        this.meetingLink = meetingLink;
        this.feedback = feedback;
    }
}
