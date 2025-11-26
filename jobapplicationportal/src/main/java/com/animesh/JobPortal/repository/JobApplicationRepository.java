package com.animesh.JobPortal.repository;

import com.animesh.JobPortal.entity.JobApplication;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface JobApplicationRepository extends JpaRepository<JobApplication,Long> {

    boolean existsByJob_IdAndCandidate_Id(Long jobId, Long candidateId);

    Page<JobApplication> findByCandidate_IdOrderByAppliedAtDesc(Long candidateId , Pageable pageable);

    Page<JobApplication> findByJob_IdOrderByAppliedAtDesc(Long jobId, Pageable pageable);

}
