package com.animesh.JobPortal.service.impl;

import com.animesh.JobPortal.dto.JobResponseDto;
import com.animesh.JobPortal.dto.PaginationResponse;
import com.animesh.JobPortal.dto.UserResponseDto;
import com.animesh.JobPortal.entity.Job;
import com.animesh.JobPortal.entity.User;
import com.animesh.JobPortal.exceptions.DataNotFoundException;
import com.animesh.JobPortal.repository.JobRepository;
import com.animesh.JobPortal.repository.UserRepository;
import com.animesh.JobPortal.service.AdminService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AdminServiceImpl implements AdminService {

    private final UserRepository userRepository;
    private final ModelMapper modelMapper;
    private final JobRepository jobRepository;
    private final com.animesh.JobPortal.repository.JobApplicationRepository jobApplicationRepository;

    @Override
    public PaginationResponse<UserResponseDto> getAllCandidates(Pageable pageable) {

        Page<User> page = userRepository.findAllCandidates(pageable);

        List<UserResponseDto> list = page.getContent()
                .stream()
                .map(c -> modelMapper.map(c, UserResponseDto.class))
                .toList();

        return new PaginationResponse<>(
                list,
                page.getNumber(),
                page.getSize(),
                page.getTotalElements(),
                page.getTotalPages(),
                page.isLast()
        );
    }

    @Override
    public PaginationResponse<UserResponseDto> getAllRecruiters(Pageable pageable) {
        Page<User> page = userRepository.findAllRecruiters(pageable);

        List<UserResponseDto> list = page.getContent()
                .stream()
                .map(c -> modelMapper.map(c, UserResponseDto.class))
                .toList();

        return new PaginationResponse<>(
                list,
                page.getNumber(),
                page.getSize(),
                page.getTotalElements(),
                page.getTotalPages(),
                page.isLast()
        );
    }

    @Override
    public PaginationResponse<JobResponseDto> getAllJobs(Pageable pageable) {

        Page<Job> jobs = jobRepository.findAllByIsActiveTrueOrderByCreatedAtDesc(pageable);

        List<JobResponseDto> jobDtos = jobs.getContent().stream()
                .map(job -> modelMapper.map(job, JobResponseDto.class))
                .collect(Collectors.toList());

        return new PaginationResponse<>(
                jobDtos,
                jobs.getNumber(),
                jobs.getSize(),
                jobs.getTotalElements(),
                jobs.getTotalPages(),
                jobs.isLast()
        );
    }

    @Override
    @Transactional
    public void deleteUser(Long id) {

        User user = userRepository.findByIdAndIsActiveTrue(id)
                .orElseThrow(() -> new DataNotFoundException("User not found"));

        user.setIsActive(false);
        userRepository.save(user);
    }

    @Override
    public void deleteJob(Long id) {

        Job job = jobRepository.findByIdAndIsActiveTrue(id)
                .orElseThrow(() -> new DataNotFoundException("Job not found"));

        job.setIsActive(false);

        jobRepository.save(job);
    }
    @Override
    public java.io.ByteArrayInputStream exportCandidates() {
        List<User> candidates = userRepository.findAllCandidates(Pageable.unpaged()).getContent();
        return com.animesh.JobPortal.utils.ExcelHelper.usersToExcel(candidates);
    }

    @Override
    public java.io.ByteArrayInputStream exportRecruiters() {
        List<User> recruiters = userRepository.findAllRecruiters(Pageable.unpaged()).getContent();
        return com.animesh.JobPortal.utils.ExcelHelper.usersToExcel(recruiters);
    }

    @Override
    public java.io.ByteArrayInputStream exportApplications() {
        List<com.animesh.JobPortal.entity.JobApplication> applications = jobApplicationRepository.findAll();
        return com.animesh.JobPortal.utils.ExcelHelper.applicationsToExcel(applications);
    }
}
