package com.nextround.nextroundapi.service;

import com.nextround.nextroundapi.dtos.InterviewStageRequest;
import com.nextround.nextroundapi.dtos.InterviewStageResponse;
import com.nextround.nextroundapi.entity.Company;
import com.nextround.nextroundapi.entity.InterviewStage;
import com.nextround.nextroundapi.entity.JobApplication;
import com.nextround.nextroundapi.entity.User;
import com.nextround.nextroundapi.enums.StageStatus;
import com.nextround.nextroundapi.exception.ResourceNotFoundException;
import com.nextround.nextroundapi.mapper.InterviewStageMapper;
import com.nextround.nextroundapi.repository.CompanyRepository;
import com.nextround.nextroundapi.repository.InterviewStageRepository;
import com.nextround.nextroundapi.repository.JobApplicationRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@Transactional
public class InterviewStageService {
    private final InterviewStageRepository interviewStageRepository;
    private final JobApplicationRepository jobApplicationRepository;
    private final CompanyRepository companyRepository;

    public InterviewStageService(InterviewStageRepository interviewStageRepository,
                                 JobApplicationRepository jobApplicationRepository,
                                 CompanyRepository companyRepository){
        this.interviewStageRepository = interviewStageRepository;
        this.jobApplicationRepository = jobApplicationRepository;
        this.companyRepository = companyRepository;
    }

    private static String clean(String value) {
        if (value == null) return null;
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }

    private InterviewStage getOwnedStage(UUID id, User user){
        return interviewStageRepository.findByIdAndUserId(id, user.getId()).orElseThrow(() -> new ResourceNotFoundException("Interview stage not found with id: " + id));
    }

    private JobApplication getOwnedApplication(UUID applicationId, User user){
        return jobApplicationRepository.findByIdAndUserId(applicationId, user.getId()).orElseThrow(() -> new ResourceNotFoundException("Job application not found with id: " + applicationId));
    }

    public InterviewStageResponse createInterviewStage(UUID applicationId, InterviewStageRequest request, User user){
        JobApplication application = getOwnedApplication(applicationId, user);

        InterviewStage newStage = new InterviewStage(user, application, request.stageType(),
                clean(request.label()), request.scheduledAt(), request.status(),
                clean(request.meetingLink()), clean(request.feedback()));

        return InterviewStageMapper.toDto(interviewStageRepository.save(newStage));
    }


    public InterviewStageResponse editInterviewStage(UUID id, InterviewStageRequest request, User user) {
        InterviewStage stage = getOwnedStage(id, user);
        stage.setStageType(request.stageType());
        stage.setLabel(clean(request.label()));
        stage.setScheduledAt(request.scheduledAt());
        stage.setStatus(request.status() != null ? request.status() : StageStatus.SCHEDULED);
        stage.setMeetingLink(clean(request.meetingLink()));
        stage.setFeedback(clean(request.feedback()));
        return InterviewStageMapper.toDto(stage);
    }

    public void deleteInterviewStage(UUID id, User user){
        interviewStageRepository.delete(getOwnedStage(id, user));
    }
}
