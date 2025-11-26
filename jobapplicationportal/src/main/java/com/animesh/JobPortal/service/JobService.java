package com.animesh.JobPortal.service;

import com.animesh.JobPortal.dto.JobCreateRequest;
import com.animesh.JobPortal.dto.JobResponseDto;
import com.animesh.JobPortal.entity.User;
import jakarta.validation.Valid;

public interface JobService {
    JobResponseDto createJob(Long userId,@Valid JobCreateRequest request);

    com.animesh.JobPortal.dto.PaginationResponse<JobResponseDto> getAllJobs(org.springframework.data.domain.Pageable pageable);
}
