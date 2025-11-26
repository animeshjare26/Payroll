package com.animesh.JobPortal.service.impl;

import com.animesh.JobPortal.dto.JobApplicationRequest;
import com.animesh.JobPortal.dto.JobApplicationResponse;
import com.animesh.JobPortal.dto.MailBody;
import com.animesh.JobPortal.dto.PaginationResponse;
import com.animesh.JobPortal.entity.Job;
import com.animesh.JobPortal.entity.JobApplication;
import com.animesh.JobPortal.entity.User;
import com.animesh.JobPortal.exceptions.DataNotFoundException;
import com.animesh.JobPortal.exceptions.ResourceAlreadyExist;
import com.animesh.JobPortal.exceptions.UnauthorizedException;
import com.animesh.JobPortal.repository.JobApplicationRepository;
import com.animesh.JobPortal.repository.JobRepository;
import com.animesh.JobPortal.repository.UserRepository;
import com.animesh.JobPortal.service.JobApplicationService;
import com.animesh.JobPortal.service.NotificationService;
import com.sun.jdi.request.InvalidRequestStateException;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class JobApplicationServiceImpl implements JobApplicationService {

    private final JobApplicationRepository jobApplicationRepository;
    private final ModelMapper modelMapper;
    private final JobRepository jobRepository;
    private final UserRepository userRepository;
    private final NotificationService notificationService;

    @Override
    public JobApplicationResponse apply(Long jobId, Long userId, JobApplicationRequest jobApplicationRequest) {

        Job job = jobRepository.findByIdAndIsActiveTrue(jobId)
                .orElseThrow(() -> new DataNotFoundException("Job not found with id: " + jobId));

        User user = userRepository.findByIdAndIsActiveTrue(userId)
                .orElseThrow(() -> new DataNotFoundException("Candidate not found with id:" + userId));

        if (jobApplicationRepository.existsByJob_IdAndCandidate_Id(jobId, userId)) {
            throw new ResourceAlreadyExist("You have already applied to this Job !");
        }

        JobApplication application = new JobApplication();
        application.setJob(job);
        application.setCandidate(user);
        application.setStatus("APPLIED");
        application.setAppliedAt(LocalDateTime.now());

        jobApplicationRepository.save(application);

        //email to recruiter
        notificationService.sendSimpleMail(
                MailBody.builder()
                        .to(job.getRecruiter().getEmail())
                        .subject("New Job Application Received")
                        .body(user.getFirstName() + " applied for job: " + job.getTitle())
                        .build()
        );

        //email to candidate
        notificationService.sendSimpleMail(
                MailBody.builder()
                        .to(user.getEmail())
                        .subject("Application Submitted")
                        .body("Your application for: " + job.getTitle() + " has been submitted.")
                        .build()
        );
        System.out.println("Recruiter Email: " + job.getRecruiter().getEmail());


        JobApplicationResponse res = new JobApplicationResponse();
        res.setApplicationId(application.getId());
        res.setJobId(job.getId());
        res.setJobTitle(job.getTitle());
        res.setStatus(application.getStatus());
        res.setCandidateName(user.getFirstName() + " " + user.getLastName());
        res.setCandidateEmail(user.getEmail());
        res.setAppliedAt(application.getAppliedAt());
        return res;
    }

    @Override
    public PaginationResponse<JobApplicationResponse> getMyApplications(Long userId, Pageable pageable) {

        Page<JobApplication> page = jobApplicationRepository.findByCandidate_IdOrderByAppliedAtDesc(userId, pageable);


        List<JobApplicationResponse> responses = page.getContent().stream().map(this::mapToResponse).toList();

        return new PaginationResponse<>(
                responses,
                page.getNumber(),
                page.getSize(),
                page.getTotalElements(),
                page.getTotalPages(),
                page.isLast()
        );
    }

    @Override
    public PaginationResponse<JobApplicationResponse> getJobApplicants(Long jobId, Long recruiterId, Pageable pageable) {

        Job job = jobRepository.findByIdAndIsActiveTrue(jobId)
                .orElseThrow(() -> new DataNotFoundException("Job not found with id :" + jobId));


        if (!job.getRecruiter().getId().equals(recruiterId)){
            throw new UnauthorizedException("You are not authorized to view applicants for this job");
        }

        Page<JobApplication> page = jobApplicationRepository.findByJob_IdOrderByAppliedAtDesc(jobId, pageable);

        List<JobApplicationResponse> responses = page.getContent().stream().map(this::mapToResponse).toList();

        return new PaginationResponse<>(
                responses,
                page.getNumber(),
                page.getSize(),
                page.getTotalElements(),
                page.getTotalPages(),
                page.isLast()
        );
    }

    @Override
    public void updateApplicationStatus(Long applicationId, Long recruiterId, String status) {

        List<String> validStatuses = List.of("SHORTLISTED", "REJECTED");

        if (!validStatuses.contains(status.toUpperCase())){
            throw new InvalidRequestStateException("Invalid status: " + status);
        }

        JobApplication application = jobApplicationRepository.findById(applicationId)
                .orElseThrow(() -> new DataNotFoundException("Application not found with id: " + applicationId));


        if (!application.getJob().getRecruiter().getId().equals(recruiterId)){
            throw  new UnauthorizedException("You are not authorized to update this application");
        }

        application.setStatus(status.toUpperCase());
        jobApplicationRepository.save(application);


        notificationService.sendSimpleMail(
                MailBody.builder()
                        .to(application.getCandidate().getEmail())
                        .subject("Application Result : ")
                        .body("Your application for job " + application.getJob().getTitle() + "  is now :" + status.toUpperCase())
                        .build()
        );
    }


    private JobApplicationResponse mapToResponse(JobApplication application){

        JobApplicationResponse res = new JobApplicationResponse();
        res.setApplicationId(application.getId());
        res.setJobId(application.getJob().getId());
        res.setAppliedAt(application.getAppliedAt());
        res.setJobTitle(application.getJob().getTitle());
        res.setCandidateName(application.getCandidate().getFirstName() + " " + application.getCandidate().getLastName());
        res.setCandidateEmail(application.getCandidate().getEmail());

        return  res;
    }
}
