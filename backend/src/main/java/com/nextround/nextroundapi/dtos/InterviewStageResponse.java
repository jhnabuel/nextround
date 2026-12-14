package com.nextround.nextroundapi.dtos;

import com.nextround.nextroundapi.enums.StageStatus;
import com.nextround.nextroundapi.enums.StageType;

import java.time.Instant;
import java.util.UUID;

public record InterviewStageResponse(
        UUID id,
        UUID applicationId,
        String jobTitle,
        String companyName,
        StageType stageType,
        String label,
        Instant scheduledAt,
        StageStatus status,
        String meetingLink,
        String feedback,
        Instant createdAt,
        Instant updatedAt
) {}
