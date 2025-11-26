package com.animesh.JobPortal.dto;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class JobApplicationResponse {

    private Long applicationId;
    private Long jobId;
    private String jobTitle;
    private String status;
    private LocalDateTime appliedAt;
    private String candidateName;
    private String candidateEmail;
}
