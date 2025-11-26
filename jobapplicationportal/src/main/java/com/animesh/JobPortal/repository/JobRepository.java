package com.animesh.JobPortal.repository;

import com.animesh.JobPortal.entity.Job;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface JobRepository extends JpaRepository<Job,Long> {

    Optional<Job> findByIdAndIsActiveTrue(Long id);

    Page<Job> findAllByIsActiveTrueOrderByCreatedAtDesc(Pageable pageable);
}
