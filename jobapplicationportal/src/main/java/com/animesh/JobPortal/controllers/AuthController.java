package com.animesh.JobPortal.controllers;


import com.animesh.JobPortal.dto.*;
import com.animesh.JobPortal.service.AuthService;
import com.animesh.JobPortal.utils.GenericResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.parameters.P;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;


    @PostMapping("/login")
    public ResponseEntity<GenericResponse<LoginResponseDto>> login(@Valid @RequestBody LoginRequestDto loginRequestDto){
        LoginResponseDto login = authService.login(loginRequestDto);
        return ResponseEntity.ok(GenericResponse.success(login));
    }

    @PostMapping("/signup")
    public ResponseEntity<GenericResponse<LoginResponseDto>>  signup(@Valid @RequestBody CreateUserDto createUserDto){

        LoginResponseDto login = authService.signUp(createUserDto);
        return ResponseEntity.ok(GenericResponse.success(login));
    }

    @PostMapping("/token")
    public ResponseEntity<GenericResponse<Map<String,String>>>  refreshAccessToken(@RequestBody RefreshTokenDto refreshTokenDto){

        Map<String,String> tokenResponse = authService.refreshAccessToken(refreshTokenDto.getToken());
        return ResponseEntity.ok(GenericResponse.success(tokenResponse));
    }

    @PostMapping("/forgot-password/generate-otp")
    public ResponseEntity<GenericResponse<Object>>  generateOtp(@Valid @RequestBody EmailDto emailDto){
        authService.generateOtp(emailDto.getEmail());
        return ResponseEntity.ok(GenericResponse.success("OTP sent to user successfully"));
    }

    @PostMapping("/forgot-password/reset")
    public ResponseEntity<GenericResponse<Object>> verifyOtp(@Valid @RequestBody VerifyOTP verifyOTP){
        authService.verifyOtp(verifyOTP);
        return ResponseEntity.ok(GenericResponse.success("Password updated successfully"));
    }

    @PostMapping("/logout")
    public ResponseEntity<GenericResponse<String>>  logout(HttpServletRequest request){
        authService.logout(request);
        return ResponseEntity.ok(GenericResponse.success("Logged out successfully"));
    }

}
