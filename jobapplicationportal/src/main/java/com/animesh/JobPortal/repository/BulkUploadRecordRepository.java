package com.animesh.JobPortal.repository;

import com.animesh.JobPortal.entity.BulkUploadRecord;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface BulkUploadRecordRepository extends JpaRepository<BulkUploadRecord,Long> {

    Page<BulkUploadRecord> findByBulkUploadId(Long bulkUploadId, Pageable pageable);
}
