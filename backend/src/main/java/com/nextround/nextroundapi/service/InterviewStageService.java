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
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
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

    @Transactional(readOnly = true)
    public InterviewStageResponse getInterviewStageById(UUID id, User user){
        return InterviewStageMapper.toDto(getOwnedStage(id, user));
    }

    @Transactional(readOnly = true)
    public List<InterviewStageResponse> getStagesForApplication(UUID applicationId, User user) {
        getOwnedApplication(applicationId, user); // 404 if not yours
        return interviewStageRepository
                .findByJobApplicationIdAndUserIdOrderByScheduledAtAscCreatedAtAsc(applicationId, user.getId())
                .stream().map(InterviewStageMapper::toDto).toList();
    }


    @Transactional(readOnly = true)
    public Page<InterviewStageResponse> getAllStages(StageStatus status, boolean upcomingOnly, User user, Pageable pageable){
        UUID userId = user.getId();
        Page<InterviewStage> page;
        if(upcomingOnly){
            page = interviewStageRepository.findByUserIdAndScheduledAtGreaterThanEqual(userId, Instant.now(), pageable);
        } else if(status != null){
            page = interviewStageRepository.findByUserIdAndStatus(userId, status, pageable);
        } else{
            page = interviewStageRepository.findByUserId(userId, pageable);
        }

        return page.map(InterviewStageMapper::toDto);
    }

    @Transactional(readOnly = true)
    public Page<InterviewStageResponse> getStagesForCompany(UUID companyId, User user, Pageable pageable) {
        if (!companyRepository.existsByIdAndUserId(companyId, user.getId())) {
            throw new ResourceNotFoundException("Company with id: " + companyId + " does not exist.");
        }
        return interviewStageRepository
                .findByJobApplicationCompanyIdAndUserId(companyId, user.getId(), pageable)
                .map(InterviewStageMapper::toDto);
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
