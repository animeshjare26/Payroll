package com.animesh.JobPortal.dto;

import lombok.Data;

import java.util.List;

@Data
public class LoginResponseDto {

    private String accessToken;
    private String refreshToken;
    private String email;
    private String firstName;
    private String lastName;
    private List<RoleResponseDto> userRoles;
}
