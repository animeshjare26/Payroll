package com.animesh.JobPortal.controllers;


import com.animesh.JobPortal.dto.CreateUserDto;
import com.animesh.JobPortal.dto.UserResponseDto;
import com.animesh.JobPortal.service.UserService;
import com.animesh.JobPortal.utils.GenericResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/users")
public class UserController {

    @Autowired
    private UserService userService;


    @PostMapping
    public ResponseEntity<GenericResponse<UserResponseDto>> create(@RequestBody CreateUserDto createUserDto){
        UserResponseDto userCreated = userService.create(createUserDto);
        return ResponseEntity.status(HttpStatus.CREATED).body(GenericResponse.success(userCreated));
    }


    @GetMapping("/{id}")
    public ResponseEntity<GenericResponse<UserResponseDto>> getById(@PathVariable Long id){
        UserResponseDto user = userService.getById(id);
        return ResponseEntity.ok(GenericResponse.success(user));
    }

    @PostMapping("/profile-picture")
    public ResponseEntity<GenericResponse<String>> uploadProfilePicture(
            @RequestParam("file")MultipartFile file,
            @RequestAttribute("userId") Long userId
            ){

        String fileUrl = userService.uploadProfilePicture(userId,file);
        return ResponseEntity.ok(GenericResponse.success(fileUrl));
    }
}
