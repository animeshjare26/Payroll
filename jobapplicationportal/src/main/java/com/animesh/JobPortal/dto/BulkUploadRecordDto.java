package com.animesh.JobPortal.dto;


import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BulkUploadRecordDto {

    private Long id;
    private Long rowNumber;
    private String status;
    private String errorMessage;

    // recruiter fields from excel
    private String email;
    private String firstName;
    private String lastName;
    private String companyName;
}
