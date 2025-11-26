package com.animesh.JobPortal.repository;

import com.animesh.JobPortal.entity.User;
import jakarta.transaction.Transactional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.security.core.parameters.P;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserRepository  extends JpaRepository<User,Long> {


    Optional<User> findByIdAndIsActiveTrue(Long id);

    Optional<User> findByEmailIgnoreCaseAndIsActiveTrue(String email);

    @Modifying
    @Transactional
    @Query(value = "UPDATE users SET password = :password WHERE email = :email",nativeQuery = true)
    void updatePassword(@Param("email") String email, @Param("password") String password);


    @Query("SELECT u FROM User u JOIN u.userRoles r WHERE r.name = 'CANDIDATE'")
    Page<User>  findAllCandidates(Pageable pageable);

    @Query("SELECT u FROM User u JOIN u.userRoles r WHERE r.name = 'RECRUITER'")
    Page<User>  findAllRecruiters(Pageable pageable);

    boolean existsByEmail(String email);
}
