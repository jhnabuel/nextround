package com.nextround.nextroundapi.dtos;

import com.nextround.nextroundapi.enums.StageStatus;
import com.nextround.nextroundapi.enums.StageType;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.hibernate.validator.constraints.URL;

import java.time.Instant;

public record InterviewStageRequest(

        @NotNull(message = "Stage type is required")
        StageType stageType,

        @Size(max = 100, message = "Label cannot exceed 100 characters")
        String label,

        Instant scheduledAt,

        StageStatus status,

        @URL(message = "Meeting link must be a valid URL")
        @Size(max = 500, message = "Meeting link cannot exceed 500 characters")
        String meetingLink,

        @Size(max = 5000, message = "Feedback cannot exceed 5000 characters")
        String feedback
) {}
