package com.nextround.nextroundapi.repository;

import com.nextround.nextroundapi.entity.InterviewStage;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface InterviewStageRepository extends JpaRepository<InterviewStage, UUID> {
    Optional<InterviewStage> findByIdAndUserId(UUID id, UUID userId);

    List<InterviewStage> findByJobApplicationIdAndUserIdOrderByScheduledAtAscCreatedAtAsc(UUID jobApplicationId, UUID userId);

    @EntityGraph(attributePaths = {"jobApplication", "jobApplication.company"})
    Page<InterviewStage> findByJobApplicationCompanyIdAndUserId(UUID companyId, UUID userId, Pageable pageable);


}
