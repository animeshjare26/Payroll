package com.animesh.JobPortal.repository;

import com.animesh.JobPortal.entity.BulkUpload;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface BulkUploadRepository extends JpaRepository<BulkUpload,Long> {

}
