package com.nextround.nextroundapi.mapper;

import com.nextround.nextroundapi.dtos.InterviewStageResponse;
import com.nextround.nextroundapi.entity.InterviewStage;
import com.nextround.nextroundapi.entity.JobApplication;

public class InterviewStageMapper {

    private InterviewStageMapper() {}

    public static InterviewStageResponse toDto(InterviewStage stage) {
        JobApplication application = stage.getJobApplication();
        return new InterviewStageResponse(
                stage.getId(),
                application.getId(),
                application.getJobTitle(),
                application.getCompany().getCompanyName(),
                stage.getStageType(),
                stage.getLabel(),
                stage.getScheduledAt(),
                stage.getStatus(),
                stage.getMeetingLink(),
                stage.getFeedback(),
                stage.getCreatedAt(),
                stage.getUpdatedAt()
        );
    }
}
