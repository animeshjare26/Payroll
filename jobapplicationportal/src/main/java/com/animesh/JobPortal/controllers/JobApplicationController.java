package com.animesh.JobPortal.controllers;


import com.animesh.JobPortal.dto.JobApplicationResponse;
import com.animesh.JobPortal.dto.PaginationResponse;
import com.animesh.JobPortal.service.JobApplicationService;
import com.animesh.JobPortal.utils.GenericResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.parameters.P;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/applications")
@RequiredArgsConstructor
public class JobApplicationController {

    private final JobApplicationService jobApplicationService;


    @PreAuthorize("hasAuthority('CANDIDATE')")
    @GetMapping("/my-applications")
    public ResponseEntity<GenericResponse<PaginationResponse<JobApplicationResponse>>>  getMyApplications(
            @RequestAttribute("userId") Long userId,
            @PageableDefault(size = 10)Pageable pageable
            ){
        PaginationResponse<JobApplicationResponse> response = jobApplicationService.getMyApplications(userId,pageable);
        return ResponseEntity.ok(GenericResponse.success(response));
    }

    @PreAuthorize("hasAuthority('RECRUITER')")
    @GetMapping("/job/{jobId}")
    public ResponseEntity<GenericResponse<PaginationResponse<JobApplicationResponse>>> getJobApplicants(
            @PathVariable Long jobId,
            @RequestAttribute("userId") Long recruiterId,
            @PageableDefault(size = 10) Pageable pageable
    ){
        PaginationResponse<JobApplicationResponse> response = jobApplicationService.getJobApplicants(jobId,recruiterId,pageable);
        return ResponseEntity.ok(GenericResponse.success(response));
    }


    @PreAuthorize("hasAuthority('RECRUITER')")
    @PutMapping("/{applicationId}/status")
    public ResponseEntity<GenericResponse<String>> updateApplicationStatus(
            @PathVariable Long applicationId,
            @RequestAttribute("userId") Long recruiterId,
            @RequestParam String status
    ){
                jobApplicationService.updateApplicationStatus(applicationId,recruiterId,status);

                return ResponseEntity.ok(GenericResponse.success("Application status updated successfully!"));
    }
}
