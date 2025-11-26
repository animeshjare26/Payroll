package com.animesh.JobPortal.service;

import com.animesh.JobPortal.dto.JobResponseDto;
import com.animesh.JobPortal.dto.PaginationResponse;
import com.animesh.JobPortal.dto.UserResponseDto;
import org.springframework.data.domain.Pageable;

public interface AdminService {
    PaginationResponse<UserResponseDto> getAllCandidates(Pageable pageable);

    PaginationResponse<UserResponseDto> getAllRecruiters(Pageable pageable);

    PaginationResponse<JobResponseDto> getAllJobs(Pageable pageable);

    void deleteUser(Long id);

    java.io.ByteArrayInputStream exportCandidates();

    java.io.ByteArrayInputStream exportRecruiters();

    java.io.ByteArrayInputStream exportApplications();
}
