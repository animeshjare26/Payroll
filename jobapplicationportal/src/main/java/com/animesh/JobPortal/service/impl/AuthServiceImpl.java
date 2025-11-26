package com.animesh.JobPortal.service.impl;

import com.animesh.JobPortal.dto.*;
import com.animesh.JobPortal.entity.ForgotPassword;
import com.animesh.JobPortal.entity.Role;
import com.animesh.JobPortal.entity.User;
import com.animesh.JobPortal.enums.RoleType;
import com.animesh.JobPortal.enums.TokenType;
import com.animesh.JobPortal.exceptions.DataNotFoundException;
import com.animesh.JobPortal.exceptions.UnauthorizedException;
import com.animesh.JobPortal.repository.ForgotPasswordRepository;
import com.animesh.JobPortal.repository.RoleRepository;
import com.animesh.JobPortal.repository.UserRepository;
import com.animesh.JobPortal.security.jwt.JwtUtils;
import com.animesh.JobPortal.security.service.UserDetailsImpl;
import com.animesh.JobPortal.service.AuthService;
import com.animesh.JobPortal.service.NotificationService;
import com.animesh.JobPortal.service.UserService;
import io.jsonwebtoken.Claims;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.transaction.Transactional;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.*;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl  implements AuthService {


    private final AuthenticationManager authenticationManager;
    private final JwtUtils jwtUtils;
    private final ModelMapper modelMapper;
    private final PasswordEncoder passwordEncoder;
    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final UserService userService;
    private final ForgotPasswordRepository forgotPasswordRepository;
    private final NotificationService notificationService;
    private final TokenBlacklistService tokenBlacklistService;

    @Override
    public LoginResponseDto signUp(CreateUserDto createUserDto) {


        String password = createUserDto.getPassword();
        String passwordRegex = "^(?=.*[0-9])(?=.*[a-z])(?=.*[A-Z])(?=.*[@#$%^&+=])(?=\\S+$).{8,}$";

        if (password == null || !password.matches(passwordRegex)) {
            throw new IllegalArgumentException("Password must be at least 8 characters long, contain 1 capital letter, 1 special character, and 1 numeric character.");
        }

        UserResponseDto userResponseDto = userService.create(createUserDto);


        String refreshToken = jwtUtils.generateAccessToken(userResponseDto.getEmail());
        String accessToken = jwtUtils.generateRefreshToken(userResponseDto.getEmail());



        LoginResponseDto loginResponseDto = new LoginResponseDto();
        loginResponseDto.setRefreshToken(refreshToken);
        loginResponseDto.setAccessToken(accessToken);
        loginResponseDto.setEmail(userResponseDto.getEmail());
        loginResponseDto.setFirstName(userResponseDto.getFirstName());
        loginResponseDto.setLastName(userResponseDto.getLastName());
        loginResponseDto.setUserRoles(userResponseDto.getRoles());
        return loginResponseDto;
    }

    @Override
    public LoginResponseDto login(LoginRequestDto loginRequestDto) {

        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(loginRequestDto.getEmail(), loginRequestDto.getPassword())
        );

        UserDetailsImpl userDetails = (UserDetailsImpl) authentication.getPrincipal();
        SecurityContextHolder.getContext().setAuthentication(authentication);



        String refreshToken = jwtUtils.generateAccessToken( userDetails.getEmail());

        String accessToken = jwtUtils.generateRefreshToken(userDetails.getEmail());


        User user = userRepository.findByIdAndIsActiveTrue(userDetails.getId())
                .orElseThrow(() -> new DataNotFoundException("User not found while logging"));


        LoginResponseDto loginResponseDto = new LoginResponseDto();

        loginResponseDto.setRefreshToken(refreshToken);
        loginResponseDto.setAccessToken(accessToken);
        loginResponseDto.setEmail(user.getEmail());
        loginResponseDto.setFirstName(user.getFirstName());
        loginResponseDto.setLastName(user.getLastName());

        List<RoleResponseDto> userRoles = user.getUserRoles().stream().map(n -> modelMapper.map(n, RoleResponseDto.class)).toList();

        loginResponseDto.setUserRoles(userRoles);
        return loginResponseDto;
    }

    @Override
    public Map<String, String> refreshAccessToken(String refreshToken) {

        // Validate refresh token first (signature + expiry)
        if (!jwtUtils.validateRefreshToken(refreshToken)) {
            throw new UnauthorizedException("Invalid or expired refresh token");
        }

        String email = jwtUtils.extractEmailFromRefreshToken(refreshToken);

        User user = userRepository.findByEmailIgnoreCaseAndIsActiveTrue(email)
                .orElseThrow(() -> new UnauthorizedException("Unauthorized"));


        String newRefreshToken = jwtUtils.generateRefreshToken( user.getEmail());
        String newAccessToken = jwtUtils.generateAccessToken(user.getEmail());

        return Map.of(
                "refreshToken" ,newRefreshToken,
                "accessToken",newAccessToken

        );
    }

    @Override
    @Transactional
    public void generateOtp(String email) {

        User user = userRepository.findByEmailIgnoreCaseAndIsActiveTrue(email)
                .orElseThrow(() -> new DataNotFoundException("User not found with email  : " + email));

        int otp = generateOtp();

        Optional<ForgotPassword> forgotPassword = forgotPasswordRepository.findByUserAndIsActiveTrue(user);

        if (forgotPassword.isEmpty()){

            ForgotPassword build = ForgotPassword.builder()
                    .otp(otp)
                    .expirationTime( new Date(System.currentTimeMillis() + 5 * 1000 * 60))
                    .user(user)
                    .isActive(Boolean.TRUE)
                    .build();

            forgotPasswordRepository.save(build);
        }else {

            //updated otp after expiration for user
            ForgotPassword toUpdateForgotPassword = forgotPassword.get();
            toUpdateForgotPassword.setOtp(otp);
            toUpdateForgotPassword.setExpirationTime(new Date(System.currentTimeMillis() + 5 * 1000 * 60));

            forgotPasswordRepository.save(toUpdateForgotPassword);
        }

        MailBody mailBody = MailBody.builder()
                .to(email)
                .subject("OTP for Forgot Password Request")
                .body("This is the OTP for Forgot Password request : " + otp)
                .build();

        notificationService.sendSimpleMail(mailBody);

    }

    @Override
    public void verifyOtp(VerifyOTP verifyOTP) {

        User user = userRepository.findByEmailIgnoreCaseAndIsActiveTrue(verifyOTP.getEmail())
                .orElseThrow(() -> new DataNotFoundException("User not found with email :" + verifyOTP.getEmail()));

        ForgotPassword forgotPassword = forgotPasswordRepository.findByOtpAndUserAndIsActiveTrue(verifyOTP.getOtp(), user)
                .orElseThrow(() -> new DataNotFoundException("Invalid otp"));


        if (forgotPassword.getExpirationTime().before(Date.from(Instant.now()))){

            throw new DataNotFoundException("Otp is expired");
        }

        String encodedPassword = passwordEncoder.encode(verifyOTP.getPassword());

        userRepository.updatePassword(verifyOTP.getEmail(), encodedPassword);
    }

    @Override
    public void logout(HttpServletRequest request) {

        String authHeader = request.getHeader("Authorization");

        if (authHeader == null || !authHeader.startsWith("Bearer ")){
            throw new RuntimeException("Token missing");
        }

        String token = authHeader.substring(7);
        long expiry = jwtUtils.getAccessTokenExpiryInMillis(token);

        tokenBlacklistService.blacklistToken(token,expiry);
    }

    private int generateOtp(){
        int min = 1000;
        int max = 9999;
        int randomInt = (int) Math.floor(Math.random() * (max - min + 1) + min);
        return randomInt;
    }
}
