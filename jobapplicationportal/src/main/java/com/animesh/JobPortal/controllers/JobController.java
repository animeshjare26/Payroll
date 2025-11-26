package com.animesh.JobPortal.controllers;

import com.animesh.JobPortal.dto.JobApplicationRequest;
import com.animesh.JobPortal.dto.JobApplicationResponse;
import com.animesh.JobPortal.dto.JobCreateRequest;
import com.animesh.JobPortal.dto.JobResponseDto;
import com.animesh.JobPortal.service.JobApplicationService;
import com.animesh.JobPortal.service.JobService;
import com.animesh.JobPortal.utils.GenericResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.apache.coyote.BadRequestException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/jobs")
@RequiredArgsConstructor
public class JobController {

    private final JobService jobService;
    private final JobApplicationService jobApplicationService;

    @PreAuthorize("hasAuthority('RECRUITER')")
    @PostMapping
    public ResponseEntity<GenericResponse<JobResponseDto>> createJob(
            @RequestAttribute("userId") Long userId,
            @Valid @RequestBody JobCreateRequest request) {

        JobResponseDto response = jobService.createJob(userId ,request);

        return ResponseEntity.status(HttpStatus.CREATED).body(GenericResponse.success(response));
    }

    @GetMapping
    public ResponseEntity<GenericResponse<com.animesh.JobPortal.dto.PaginationResponse<JobResponseDto>>> getAllJobs(
            @org.springframework.data.web.PageableDefault(size = 10) org.springframework.data.domain.Pageable pageable
    ) {
        return ResponseEntity.ok(GenericResponse.success(jobService.getAllJobs(pageable)));
    }

    @PreAuthorize("hasAuthority('CANDIDATE')")
    @PostMapping("/{jobId}/apply")
    public ResponseEntity<GenericResponse<JobApplicationResponse>> apply(@PathVariable Long jobId,
                                                                         @RequestAttribute("userId") Long userId,
                                                                         @RequestBody(required = false) JobApplicationRequest jobApplicationRequest
    ) {
        JobApplicationResponse response = jobApplicationService.apply(jobId, userId, jobApplicationRequest);

        return ResponseEntity.status(HttpStatus.CREATED).body(GenericResponse.success(response));
    }
}
