package com.nextround.nextroundapi.service;


import com.nextround.nextroundapi.dtos.InterviewStageRequest;
import com.nextround.nextroundapi.dtos.InterviewStageResponse;
import com.nextround.nextroundapi.entity.Company;
import com.nextround.nextroundapi.entity.InterviewStage;
import com.nextround.nextroundapi.entity.JobApplication;
import com.nextround.nextroundapi.entity.User;
import com.nextround.nextroundapi.enums.*;
import com.nextround.nextroundapi.exception.ResourceNotFoundException;
import com.nextround.nextroundapi.repository.CompanyRepository;
import com.nextround.nextroundapi.repository.InterviewStageRepository;
import com.nextround.nextroundapi.repository.JobApplicationRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.within;
import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class InterviewStageServiceTest {
    @Mock
    private InterviewStageRepository interviewStageRepository;

    @Mock
    private JobApplicationRepository jobApplicationRepository;

    @Mock private CompanyRepository companyRepository;

    @InjectMocks
    private InterviewStageService interviewStageService;

    private User currentUser;
    private UUID currentUserId;
    private Company sampleCompany;
    private UUID companyId;
    private JobApplication sampleApplication;
    private UUID applicationId;
    private InterviewStage sampleStage;
    private UUID stageId;
    private Instant scheduledAt;
    private Pageable pageable;

    @BeforeEach
    void setup(){
        currentUserId = UUID.randomUUID();
        currentUser = new User("john@nextround.dev", "hash", "John", "Doe", Role.USER);
        currentUser.setId(currentUserId);

        companyId = UUID.randomUUID();
        sampleCompany = new Company("Canva", "https://canva.com", "Design", "Manila", currentUser);
        sampleCompany.setId(companyId);

        applicationId = UUID.randomUUID();
        sampleApplication = new JobApplication(
                currentUser,
                sampleCompany,
                "Backend Engineer",
                "https://canva.com/jobs/1",
                ApplicationStatus.APPLIED,
                WorkLocationType.REMOTE,
                BigDecimal.valueOf(90000),
                BigDecimal.valueOf(120000),
                "PHP",
                LocalDate.of(2026, 11, 1)
        );
        sampleApplication.setId(applicationId);

        scheduledAt = Instant.parse("2026-12-20T07:00:00Z");
        stageId = UUID.randomUUID();
        sampleStage = new InterviewStage(currentUser, sampleApplication, StageType.BEHAVIORAL,
                "Canva Behavioral Interview", scheduledAt, StageStatus.SCHEDULED, "https://meet.google.com/abc-defg-hij", null);

        sampleStage.setId(stageId);
        pageable = PageRequest.of(0, 15);
    }


    @Nested
    @DisplayName("Create interview stage")
    class CreateInterviewStageTests {

        @Test
        @DisplayName("Should attach the stage to the owned application and current user, then persist it")
        void createInterviewStage_Success() {
            InterviewStageRequest request = new InterviewStageRequest(
                    StageType.TECHNICAL, "System design", scheduledAt,
                    StageStatus.SCHEDULED, "https://meet.google.com/xyz", "Prepare caching questions");

            when(jobApplicationRepository.findByIdAndUserId(applicationId, currentUserId))
                    .thenReturn(Optional.of(sampleApplication));
            when(interviewStageRepository.save(any(InterviewStage.class)))
                    .thenAnswer(inv -> inv.getArgument(0));

            InterviewStageResponse response =
                    interviewStageService.createInterviewStage(applicationId, request, currentUser);

            ArgumentCaptor<InterviewStage> captor = ArgumentCaptor.forClass(InterviewStage.class);
            verify(interviewStageRepository).save(captor.capture());
            InterviewStage saved = captor.getValue();

            assertThat(saved.getUser()).isSameAs(currentUser);
            assertThat(saved.getJobApplication()).isSameAs(sampleApplication);
            assertThat(saved.getStageType()).isEqualTo(StageType.TECHNICAL);
            assertThat(saved.getLabel()).isEqualTo("System design");
            assertThat(saved.getScheduledAt()).isEqualTo(scheduledAt);
            assertThat(saved.getStatus()).isEqualTo(StageStatus.SCHEDULED);
            assertThat(saved.getMeetingLink()).isEqualTo("https://meet.google.com/xyz");
            assertThat(saved.getFeedback()).isEqualTo("Prepare caching questions");

            assertThat(response.applicationId()).isEqualTo(applicationId);
            assertThat(response.jobTitle()).isEqualTo("Backend Engineer");
            assertThat(response.companyName()).isEqualTo("Canva");
        }

        @Test
        @DisplayName("Should default status to SCHEDULED when the request omits it")
        void createInterviewStage_NullStatus_DefaultsToScheduled() {
            InterviewStageRequest request = new InterviewStageRequest(
                    StageType.RECRUITER_SCREEN, null, null, null, null, null);

            when(jobApplicationRepository.findByIdAndUserId(applicationId, currentUserId))
                    .thenReturn(Optional.of(sampleApplication));
            when(interviewStageRepository.save(any(InterviewStage.class)))
                    .thenAnswer(inv -> inv.getArgument(0));

            InterviewStageResponse response =
                    interviewStageService.createInterviewStage(applicationId, request, currentUser);

            assertThat(response.status()).isEqualTo(StageStatus.SCHEDULED);
        }

        @Test
        @DisplayName("Should throw ResourceNotFoundException when creating a stage on an application the user does not own")
        void createInterviewStage_ApplicationNotOwned_ThrowsResourceNotFound(){
            InterviewStageRequest request = new InterviewStageRequest(
                    StageType.TECHNICAL, "Technical Round #1", scheduledAt,
                    StageStatus.SCHEDULED, "https://meet.google.com", null);

            when(jobApplicationRepository.findByIdAndUserId(applicationId, currentUserId)).thenReturn(Optional.empty());



            assertThrows(ResourceNotFoundException.class, () ->
                interviewStageService.createInterviewStage(applicationId, request, currentUser)
            );

            verify(interviewStageRepository, never()).save(any());

        }

        @Test
        @DisplayName("Should convert blank optional strings to null on create")
        void createInterviewStage_BlankStrings_BecomeNull() {
            InterviewStageRequest request = new InterviewStageRequest(
                    StageType.TECHNICAL, "   ", null, null, "   ", "   ");

            when(jobApplicationRepository.findByIdAndUserId(applicationId, currentUserId))
                    .thenReturn(Optional.of(sampleApplication));
            when(interviewStageRepository.save(any(InterviewStage.class)))
                    .thenAnswer(inv -> inv.getArgument(0));

            interviewStageService.createInterviewStage(applicationId, request, currentUser);

            ArgumentCaptor<InterviewStage> captor = ArgumentCaptor.forClass(InterviewStage.class);
            verify(interviewStageRepository).save(captor.capture());
            InterviewStage saved = captor.getValue();

            assertThat(saved.getLabel()).isNull();
            assertThat(saved.getMeetingLink()).isNull();
            assertThat(saved.getFeedback()).isNull();
        }
    }

    @Nested
    @DisplayName("Read interview stages")
    class ReadInterviewStageTests {

        @Test
        @DisplayName("Should return an owned stage by id")
        void getInterviewStageById_Success() {
            when(interviewStageRepository.findByIdAndUserId(stageId, currentUserId))
                    .thenReturn(Optional.of(sampleStage));

            InterviewStageResponse response = interviewStageService.getInterviewStageById(stageId, currentUser);

            assertThat(response.id()).isEqualTo(stageId);
            assertThat(response.stageType()).isEqualTo(StageType.BEHAVIORAL);
            assertThat(response.companyName()).isEqualTo("Canva");
        }

        @Test
        @DisplayName("Should list stages of an owned application in repository order")
        void getStagesForApplication_Success() {
            InterviewStage later = new InterviewStage(
                    currentUser, sampleApplication, StageType.TECHNICAL, "Live coding",
                    scheduledAt.plus(3, ChronoUnit.DAYS), StageStatus.SCHEDULED, null, null);
            later.setId(UUID.randomUUID());

            when(jobApplicationRepository.findByIdAndUserId(applicationId, currentUserId))
                    .thenReturn(Optional.of(sampleApplication));
            when(interviewStageRepository
                    .findByJobApplicationIdAndUserIdOrderByScheduledAtAscCreatedAtAsc(applicationId, currentUserId))
                    .thenReturn(List.of(sampleStage, later));

            List<InterviewStageResponse> result =
                    interviewStageService.getStagesForApplication(applicationId, currentUser);

            assertThat(result).extracting(InterviewStageResponse::stageType)
                    .containsExactly(StageType.BEHAVIORAL, StageType.TECHNICAL);
        }

        @Test
        @DisplayName("Should page stages under an owned company")
        void getStagesForCompany_Success() {
            when(companyRepository.existsByIdAndUserId(companyId, currentUserId)).thenReturn(true);
            when(interviewStageRepository.findByJobApplicationCompanyIdAndUserId(companyId, currentUserId, pageable))
                    .thenReturn(new PageImpl<>(List.of(sampleStage), pageable, 1));

            Page<InterviewStageResponse> result =
                    interviewStageService.getStagesForCompany(companyId, currentUser, pageable);

            assertThat(result.getTotalElements()).isEqualTo(1);
            assertThat(result.getContent().getFirst().id()).isEqualTo(stageId);
        }

        @Test
        @DisplayName("Should page all of the user's stages when upcoming is false")
        void getAllStages_All() {
            when(interviewStageRepository.findByUserId(currentUserId, pageable))
                    .thenReturn(new PageImpl<>(List.of(sampleStage), pageable, 1));

            Page<InterviewStageResponse> result =
                    interviewStageService.getAllStages(null,false, currentUser, pageable);

            assertThat(result.getContent()).hasSize(1);
            verify(interviewStageRepository, never())
                    .findByUserIdAndScheduledAtGreaterThanEqual(any(), any(), any());
        }

        @Test
        @DisplayName("Should query from the current time when upcoming is true")
        void getAllStages_UpcomingOnly() {
            when(interviewStageRepository.findByUserIdAndScheduledAtGreaterThanEqual(
                    eq(currentUserId), any(Instant.class), eq(pageable)))
                    .thenReturn(new PageImpl<>(List.of(sampleStage), pageable, 1));

            interviewStageService.getAllStages(null,true, currentUser, pageable);

            ArgumentCaptor<Instant> fromCaptor = ArgumentCaptor.forClass(Instant.class);
            verify(interviewStageRepository).findByUserIdAndScheduledAtGreaterThanEqual(
                    eq(currentUserId), fromCaptor.capture(), eq(pageable));
            assertThat(fromCaptor.getValue()).isCloseTo(Instant.now(), within(5, ChronoUnit.SECONDS));
            verify(interviewStageRepository, never()).findByUserId(any(), any());
        }

        @Test
        @DisplayName("Should page the user's stages filtered by status")
        void getInterviewStage_ByStatus(){
            sampleStage.setStatus(StageStatus.COMPLETED);
            when(interviewStageRepository.findByUserIdAndStatus(currentUserId, StageStatus.COMPLETED, pageable)).thenReturn(new PageImpl<>(List.of(sampleStage), pageable, 1));

            Page<InterviewStageResponse> result =
                    interviewStageService.getAllStages(StageStatus.COMPLETED, false, currentUser, pageable);

            assertThat(result.getContent()).hasSize(1);
            assertThat(result.getContent().getFirst().status()).isEqualTo(StageStatus.COMPLETED);
            verify(interviewStageRepository, never()).findByUserId(any(), any());
            verify(interviewStageRepository, never())
                    .findByUserIdAndScheduledAtGreaterThanEqual(any(), any(), any());
        }

        @Test
        @DisplayName("Should throw not found when getting a stage user does not own")
        void getInterviewStageById_GetStageNotOwned_ThrowsNotFound(){
            when(interviewStageRepository.findByIdAndUserId(stageId, currentUserId)).thenReturn(Optional.empty());

            assertThrows(ResourceNotFoundException.class, () -> interviewStageService.getInterviewStageById(stageId, currentUser));

            verifyNoMoreInteractions(interviewStageRepository);
        }

        @Test
        @DisplayName("Should throw not found when listing stages of an application the user does not own")
        void getStagesForApplication_ApplicationNotOwned_ThrowsNotFound() {
            when(jobApplicationRepository.findByIdAndUserId(applicationId, currentUserId))
                    .thenReturn(Optional.empty());

            assertThrows(ResourceNotFoundException.class,
                    () -> interviewStageService.getStagesForApplication(applicationId, currentUser));

            verify(interviewStageRepository, never())
                    .findByJobApplicationIdAndUserIdOrderByScheduledAtAscCreatedAtAsc(any(), any());
        }

        @Test
        @DisplayName("Should throw not found when listing stages of a company the user does not own")
        void getStagesForCompany_CompanyNotOwned_ThrowsNotFound() {
            when(companyRepository.existsByIdAndUserId(companyId, currentUserId)).thenReturn(false);

            assertThrows(ResourceNotFoundException.class,
                    () -> interviewStageService.getStagesForCompany(companyId, currentUser, pageable));

            verify(interviewStageRepository, never())
                    .findByJobApplicationCompanyIdAndUserId(any(), any(), any());
        }
    }

    @Nested
    @DisplayName("Edit interview stage")
    class EditInterviewStageTests {

        @Test
        @DisplayName("Should update every field on the managed entity without calling save")
        void editInterviewStage_Success() {
            Instant newTime = scheduledAt.plus(1, ChronoUnit.DAYS);
            InterviewStageRequest request = new InterviewStageRequest(
                    StageType.FINAL, "Final with CTO", newTime,
                    StageStatus.COMPLETED, "https://zoom.us/j/123", "Went well, asked about scaling");

            when(interviewStageRepository.findByIdAndUserId(stageId, currentUserId))
                    .thenReturn(Optional.of(sampleStage));

            InterviewStageResponse response =
                    interviewStageService.editInterviewStage(stageId, request, currentUser);

            assertThat(sampleStage.getStageType()).isEqualTo(StageType.FINAL);
            assertThat(sampleStage.getLabel()).isEqualTo("Final with CTO");
            assertThat(sampleStage.getScheduledAt()).isEqualTo(newTime);
            assertThat(sampleStage.getStatus()).isEqualTo(StageStatus.COMPLETED);
            assertThat(sampleStage.getMeetingLink()).isEqualTo("https://zoom.us/j/123");
            assertThat(sampleStage.getFeedback()).isEqualTo("Went well, asked about scaling");
            assertThat(response.status()).isEqualTo(StageStatus.COMPLETED);
            verify(interviewStageRepository, never()).save(any());
        }

        @Test
        @DisplayName("Should throw not found when editing a stage the user does not own")
        void editInterviewStage_StageNotOwned_ThrowsNotFound(){
            Instant newTime = scheduledAt.plus(1, ChronoUnit.DAYS);
            InterviewStageRequest request = new InterviewStageRequest(
                    StageType.FINAL, "Final with CTO", newTime,
                    StageStatus.COMPLETED, "https://zoom.us/j/123", "Went well, asked about scaling");

            when(interviewStageRepository.findByIdAndUserId(stageId, currentUserId)).thenReturn(Optional.empty());

            assertThrows(ResourceNotFoundException.class,
                    () -> interviewStageService.editInterviewStage(stageId, request, currentUser));

            verify(interviewStageRepository, never()).save(any());
            assertThat(sampleStage.getStageType()).isEqualTo(StageType.BEHAVIORAL);
            assertThat(sampleStage.getLabel()).isEqualTo("Canva Behavioral Interview");

        }

        @Test
        @DisplayName("Should apply the default status when the edit request omits it")
        void editInterviewStage_NullStatus_AppliesDefault() {
            sampleStage.setStatus(StageStatus.COMPLETED);
            InterviewStageRequest request = new InterviewStageRequest(
                    StageType.BEHAVIORAL, "Canva Behavioral Interview", scheduledAt,
                    null, null, null);

            when(interviewStageRepository.findByIdAndUserId(stageId, currentUserId))
                    .thenReturn(Optional.of(sampleStage));

            interviewStageService.editInterviewStage(stageId, request, currentUser);

            assertThat(sampleStage.getStatus()).isEqualTo(StageStatus.SCHEDULED);
        }

    }

    @Nested
    @DisplayName("Delete interview stage")
    class DeleteInterviewStageTests {

        @Test
        @DisplayName("Should delete the owned stage")
        void deleteInterviewStage_Success() {
            when(interviewStageRepository.findByIdAndUserId(stageId, currentUserId))
                    .thenReturn(Optional.of(sampleStage));

            interviewStageService.deleteInterviewStage(stageId, currentUser);

            verify(interviewStageRepository).delete(sampleStage);
        }

        @Test
        @DisplayName("Should not delete the stage not owned by the user")
        void deleteInterviewStage_StageNotOwned_ThrowsException(){
            when(interviewStageRepository.findByIdAndUserId(stageId, currentUserId)).thenReturn(Optional.empty());

            assertThrows(ResourceNotFoundException.class, () -> interviewStageService.deleteInterviewStage(stageId, currentUser));

            verify(interviewStageRepository, never()).delete(any());
        }
    }
}
