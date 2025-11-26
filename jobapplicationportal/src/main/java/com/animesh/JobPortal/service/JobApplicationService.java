package com.animesh.JobPortal.service;

import com.animesh.JobPortal.dto.JobApplicationRequest;
import com.animesh.JobPortal.dto.JobApplicationResponse;
import com.animesh.JobPortal.dto.PaginationResponse;
import org.springframework.data.domain.Pageable;

public interface JobApplicationService {
    JobApplicationResponse apply(Long jobId, Long userId, JobApplicationRequest jobApplicationRequest);

    PaginationResponse<JobApplicationResponse> getMyApplications(Long userId, Pageable pageable);

    PaginationResponse<JobApplicationResponse> getJobApplicants(Long jobId, Long recruiterId, Pageable pageable);

    void updateApplicationStatus(Long applicationId, Long recruiterId, String status);
}
