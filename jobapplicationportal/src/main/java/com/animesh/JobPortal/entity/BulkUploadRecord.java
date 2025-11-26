package com.animesh.JobPortal.entity;


import com.animesh.JobPortal.enums.RecordStatus;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Table(name = "bulk_upload_records")
public class BulkUploadRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "bulk_upload_id",nullable = false)
    private BulkUpload bulkUpload;

    private Long rowNumber;

    @Enumerated(EnumType.STRING)
    private RecordStatus status;

    @Column(columnDefinition = "TEXT")
    private String errorMessage;

    private String email;
    private String firstName;
    private String lastName;
    private String companyName;
}
