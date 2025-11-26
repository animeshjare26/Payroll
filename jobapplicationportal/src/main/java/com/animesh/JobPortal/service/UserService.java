package com.animesh.JobPortal.service;

import com.animesh.JobPortal.dto.CreateUserDto;
import com.animesh.JobPortal.dto.UserResponseDto;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;


public interface UserService {
    UserResponseDto create(CreateUserDto createUserDto);

    UserResponseDto getById(Long id);

    String uploadProfilePicture(Long userId, MultipartFile file);
}
