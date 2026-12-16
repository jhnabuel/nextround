package com.nextround.nextroundapi.repository;

import com.nextround.nextroundapi.entity.InterviewStage;
import com.nextround.nextroundapi.enums.StageStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface InterviewStageRepository extends JpaRepository<InterviewStage, UUID> {
    Optional<InterviewStage> findByIdAndUserId(UUID id, UUID userId);

    List<InterviewStage> findByJobApplicationIdAndUserIdOrderByScheduledAtAscCreatedAtAsc(UUID jobApplicationId, UUID userId);

    @EntityGraph(attributePaths = {"jobApplication", "jobApplication.company"})
    Page<InterviewStage> findByJobApplicationCompanyIdAndUserId(UUID companyId, UUID userId, Pageable pageable);

    @EntityGraph(attributePaths = {"jobApplication", "jobApplication.company"})
    Page<InterviewStage> findByUserId(UUID userId, Pageable pageable);

    @EntityGraph(attributePaths = {"jobApplication", "jobApplication.company"})
    Page<InterviewStage> findByUserIdAndStatus(UUID userId, StageStatus status, Pageable pageable);

    @EntityGraph(attributePaths = {"jobApplication", "jobApplication.company"})
    Page<InterviewStage> findByUserIdAndScheduledAtGreaterThanEqual(UUID userId, Instant from, Pageable pageable);

}
