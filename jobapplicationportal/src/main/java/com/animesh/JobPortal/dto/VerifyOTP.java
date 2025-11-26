package com.animesh.JobPortal.dto;


import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class VerifyOTP {

    @NotBlank(message = "User email cannot be blank")
    @Email(message = "User email should be a valid email")
    private String email;

    @NotNull(message = "otp is required")
    private Integer otp;

    @NotNull(message = "Password is required")
    @NotBlank(message = "Password cannot be blank")
    private String password;
}
