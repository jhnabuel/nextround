package com.nextround.nextroundapi.controller;

import com.nextround.nextroundapi.dtos.InterviewStageRequest;
import com.nextround.nextroundapi.dtos.InterviewStageResponse;
import com.nextround.nextroundapi.entity.User;
import com.nextround.nextroundapi.service.InterviewStageService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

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

    @PutMapping("/stages/{id}")
    public ResponseEntity<InterviewStageResponse> update(
            @PathVariable UUID id,
            @Valid @RequestBody InterviewStageRequest request,
            @AuthenticationPrincipal User currentUser) {
        return ResponseEntity.ok(interviewStageService.editInterviewStage(id, request, currentUser));
    }

    @DeleteMapping("/stages/{id}")
    public ResponseEntity<Void> delete(
            @PathVariable UUID id,
            @AuthenticationPrincipal User currentUser) {
        interviewStageService.deleteInterviewStage(id, currentUser);
        return ResponseEntity.noContent().build();
    }

}
