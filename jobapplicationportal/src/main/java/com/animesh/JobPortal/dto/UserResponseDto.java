package com.animesh.JobPortal.dto;

import lombok.Data;

import java.util.List;

@Data
public class UserResponseDto {

    private String email;
    private String firstName;
    private String lastName;
    private String companyName;
    private String designation;
    private List<RoleResponseDto> roles;
}
