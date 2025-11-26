package com.animesh.JobPortal.service.impl;


import com.animesh.JobPortal.dto.CreateUserDto;
import com.animesh.JobPortal.dto.RoleResponseDto;
import com.animesh.JobPortal.dto.UserResponseDto;
import com.animesh.JobPortal.entity.Role;
import com.animesh.JobPortal.entity.User;
import com.animesh.JobPortal.entity.UserRole;
import com.animesh.JobPortal.enums.RoleType;
import com.animesh.JobPortal.exceptions.DataNotFoundException;
import com.animesh.JobPortal.repository.RoleRepository;
import com.animesh.JobPortal.repository.UserRepository;
import com.animesh.JobPortal.repository.UserRoleRepository;
import com.animesh.JobPortal.service.UserService;
import com.animesh.JobPortal.utils.FileStorageUtil;
import jakarta.persistence.EntityExistsException;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class UserServiceImpl  implements UserService {

    private final ModelMapper modelMapper;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final RoleRepository roleRepository;
    private final UserRoleRepository userRoleRepository;
    private final FileStorageUtil fileStorageUtil;


    @Transactional
    public UserResponseDto create(CreateUserDto createUserDto){


       User user =  modelMapper.map(createUserDto, User.class);

        Optional<User> checkUser = userRepository.findByEmailIgnoreCaseAndIsActiveTrue(user.getEmail());

        if (checkUser.isPresent()){
            throw  new EntityExistsException("Email already exists");
        }


            user.setPassword(passwordEncoder.encode(user.getPassword()));
        user.setCreatedAt(LocalDateTime.now());

        User userCreated = userRepository.save(user);

        Role role = roleRepository.findByNameIgnoreCaseAndIsActiveTrue(RoleType.CANDIDATE.name())
                .orElseThrow(() -> new DataNotFoundException("Candidate Role not found"));


        UserRole userRole = new UserRole();
        userRole.setUserId(userCreated.getId());
        userRole.setRoleId(role.getId());

        userRoleRepository.save(userRole);

        UserResponseDto userResponseDto = modelMapper.map(userCreated, UserResponseDto.class);
        userResponseDto.setRoles(List.of(modelMapper.map(role, RoleResponseDto.class)));
        return userResponseDto;
    }

    @Override
    public UserResponseDto getById(Long id) {

        User user = userRepository.findByIdAndIsActiveTrue(id)
                .orElseThrow(() -> new DataNotFoundException("user not found with id :" + id));


        UserResponseDto userResponseDto = modelMapper.map(user, UserResponseDto.class);

        List<RoleResponseDto> list = user.getUserRoles()
                .stream().map(role -> modelMapper.map(role, RoleResponseDto.class))
                .toList();

        userResponseDto.setRoles(list);

        return userResponseDto;
    }

    @Override
    @Transactional
    public String uploadProfilePicture(Long userId, MultipartFile file) {

        User user = userRepository.findByIdAndIsActiveTrue(userId)
                .orElseThrow(()-> new DataNotFoundException("User not found with id :" + userId));


        String filePath = fileStorageUtil.saveFile(file, "profile-pictures");

        user.setProfilePicture(filePath);
        userRepository.save(user);
        return filePath;
    }
}
