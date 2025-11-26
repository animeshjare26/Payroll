package com.animesh.JobPortal.repository;

import com.animesh.JobPortal.entity.UserRole;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface UserRoleRepository  extends JpaRepository<UserRole,Long> {

    UserRole findByUserId(Long id);
}
