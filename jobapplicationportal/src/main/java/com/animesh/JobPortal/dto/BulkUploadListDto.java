package com.animesh.JobPortal.dto;

import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BulkUploadListDto {

    private Long id;
    private String fileName;
    private String filePath;
    private String status;
    private Long totalRecords;
    private Long successCount;
    private Long errorCount;
    private String uploadedBy;
    private LocalDateTime uploadedAt;
}
