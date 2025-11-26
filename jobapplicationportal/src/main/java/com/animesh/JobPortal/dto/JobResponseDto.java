package com.animesh.JobPortal.dto;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class JobResponseDto {

    private Long id;
    private String title;
    private String description;
    private String location;
    private String salaryRange;
    private Long recruiter_id;
    private LocalDateTime createdAt;
}
