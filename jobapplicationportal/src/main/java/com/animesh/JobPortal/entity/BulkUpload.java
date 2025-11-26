package com.animesh.JobPortal.entity;


import com.animesh.JobPortal.enums.BulkUploadStatus;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

@Entity
@Getter
@Setter
@Table(name = "bulk_uploads")
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class BulkUpload {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String fileName;

    private String filePath;

    @Enumerated(EnumType.STRING)
    private BulkUploadStatus bulkUploadStatus;

    private Long totalRecords;

    private Long successCount;

    private Long errorCount;

    private String uploadedBy;

    @CreationTimestamp
    private LocalDateTime uploadedAt;

    @UpdateTimestamp
    private LocalDateTime updatedAt;

}
