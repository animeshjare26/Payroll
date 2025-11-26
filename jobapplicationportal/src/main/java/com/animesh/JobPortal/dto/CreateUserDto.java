package com.animesh.JobPortal.dto;

import com.animesh.JobPortal.enums.RoleType;
import jakarta.persistence.Column;
import jakarta.validation.constraints.Email;
import lombok.Data;

import java.util.List;

@Data
public class CreateUserDto {

    @Email(message = "invalid email")
    private String email;

    private String firstName;

    private String lastName;

    @jakarta.validation.constraints.Pattern(regexp = "^(?=.*[0-9])(?=.*[a-z])(?=.*[A-Z])(?=.*[@#$%^&+=])(?=\\S+$).{8,}$", message = "Password must be at least 8 characters long, contain at least one digit, one lowercase letter, one uppercase letter, and one special character.")
    private String password;

    private String companyName;

    private String designation;

}
