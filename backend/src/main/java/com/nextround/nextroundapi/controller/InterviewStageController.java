package com.nextround.nextroundapi.controller;

import com.nextround.nextroundapi.dtos.InterviewStageRequest;
import com.nextround.nextroundapi.dtos.InterviewStageResponse;
import com.nextround.nextroundapi.entity.User;
import com.nextround.nextroundapi.enums.StageStatus;
import com.nextround.nextroundapi.service.InterviewStageService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1")
public class InterviewStageController {
    private final InterviewStageService interviewStageService;

    public InterviewStageController(InterviewStageService interviewStageService){
        this.interviewStageService = interviewStageService;
    }

    @PostMapping("/applications/{applicationId}/stages")
    public ResponseEntity<InterviewStageResponse> create(@PathVariable UUID applicationId,
                                                         @Valid @RequestBody InterviewStageRequest request,
                                                         @AuthenticationPrincipal User currentUser){
        return new ResponseEntity<>(interviewStageService.createInterviewStage(applicationId, request, currentUser), HttpStatus.CREATED);
    }

    @GetMapping("/applications/{applicationId}/stages")
    public ResponseEntity<List<InterviewStageResponse>> getByApplication(
            @PathVariable UUID applicationId,
            @AuthenticationPrincipal User currentUser) {
        return ResponseEntity.ok(
                interviewStageService.getStagesForApplication(applicationId, currentUser));
    }

    @GetMapping("/companies/{companyId}/stages")
    public ResponseEntity<Page<InterviewStageResponse>> getByCompany(
            @PathVariable UUID companyId,
            @AuthenticationPrincipal User currentUser,
            @PageableDefault(size = 15, sort = "scheduledAt", direction = Sort.Direction.ASC) Pageable pageable) {
        return ResponseEntity.ok(
                interviewStageService.getStagesForCompany(companyId, currentUser, pageable));
    }

    @GetMapping("/interview-stages/{id}")
    public ResponseEntity<InterviewStageResponse> getById(
            @PathVariable UUID id,
            @AuthenticationPrincipal User currentUser) {
        return ResponseEntity.ok(interviewStageService.getInterviewStageById(id, currentUser));
    }

    @GetMapping("/interview-stages")
    public ResponseEntity<Page<InterviewStageResponse>> getAll(@RequestParam(required = false) StageStatus status,
                                                               @RequestParam(defaultValue = "false") boolean upcoming,
                                                               @AuthenticationPrincipal User currentUser,
                                                               @PageableDefault(size = 15, sort = "scheduledAt", direction = Sort.Direction.ASC) Pageable pageable){
        return ResponseEntity.ok(interviewStageService.getAllStages(status, upcoming, currentUser, pageable));
    }

    @PutMapping("/interview-stages/{id}")
    public ResponseEntity<InterviewStageResponse> update(
            @PathVariable UUID id,
            @Valid @RequestBody InterviewStageRequest request,
            @AuthenticationPrincipal User currentUser) {
        return ResponseEntity.ok(interviewStageService.editInterviewStage(id, request, currentUser));
    }

    @DeleteMapping("/interview-stages/{id}")
    public ResponseEntity<Void> delete(
            @PathVariable UUID id,
            @AuthenticationPrincipal User currentUser) {
        interviewStageService.deleteInterviewStage(id, currentUser);
        return ResponseEntity.noContent().build();
    }

}
