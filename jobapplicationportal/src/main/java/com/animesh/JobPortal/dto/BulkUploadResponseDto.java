package com.animesh.JobPortal.dto;


import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Builder
public class BulkUploadResponseDto {

    private Long bulkUploadId;
    private String fileName;
    private String status;
    private long totalRecords;
    private long successCount;
    private long errorCount;
}
