package com.animesh.JobPortal.repository;

import com.animesh.JobPortal.entity.ForgotPassword;
import com.animesh.JobPortal.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ForgotPasswordRepository  extends JpaRepository<ForgotPassword,Long> {

    Optional<ForgotPassword> findByUserAndIsActiveTrue(User user);

    Optional<ForgotPassword> findByOtpAndUserAndIsActiveTrue(Integer otp , User user);
}
