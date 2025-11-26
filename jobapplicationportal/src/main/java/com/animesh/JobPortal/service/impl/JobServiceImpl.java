package com.animesh.JobPortal.service.impl;

import com.animesh.JobPortal.dto.JobCreateRequest;
import com.animesh.JobPortal.dto.JobResponseDto;
import com.animesh.JobPortal.entity.Job;
import com.animesh.JobPortal.entity.User;
import com.animesh.JobPortal.exceptions.DataNotFoundException;
import com.animesh.JobPortal.repository.JobRepository;
import com.animesh.JobPortal.repository.UserRepository;
import com.animesh.JobPortal.service.JobService;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class JobServiceImpl implements JobService {

    private final ModelMapper modelMapper;
    private final UserRepository userRepository;
    private final JobRepository jobRepository;

    @Override
    public JobResponseDto createJob(Long userId,JobCreateRequest request) {

        User recruiter = userRepository.findByIdAndIsActiveTrue(userId)
                .orElseThrow(() -> new DataNotFoundException("user not found with id : " + userId));


        Job job = new Job();

        job.setTitle(request.getTitle());
        job.setDescription(request.getDescription());
        job.setLocation(request.getLocation());
        job.setSalaryRange(request.getSalaryRange());
        job.setRecruiter(recruiter);
        job.setCreatedAt(LocalDateTime.now());

        jobRepository.save(job);

        JobResponseDto jobResponseDto = modelMapper.map(job, JobResponseDto.class);

        return jobResponseDto;
    }

    @Override
    public com.animesh.JobPortal.dto.PaginationResponse<JobResponseDto> getAllJobs(org.springframework.data.domain.Pageable pageable) {
        org.springframework.data.domain.Page<Job> page = jobRepository.findAllByIsActiveTrueOrderByCreatedAtDesc(pageable);
        java.util.List<JobResponseDto> list = page.getContent().stream()
                .map(job -> modelMapper.map(job, JobResponseDto.class))
                .toList();

        return new com.animesh.JobPortal.dto.PaginationResponse<>(
                list,
                page.getNumber(),
                page.getSize(),
                page.getTotalElements(),
                page.getTotalPages(),
                page.isLast()
        );
    }
}
