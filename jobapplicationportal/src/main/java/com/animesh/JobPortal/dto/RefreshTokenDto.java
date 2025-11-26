package com.animesh.JobPortal.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class RefreshTokenDto {


    @NotNull(message = "Refresh token cannot be null")
    @NotBlank(message = "Refresh token cannot be blank")
    @NotEmpty(message = "Refresh token cannot be empty")
    private String token;
}
