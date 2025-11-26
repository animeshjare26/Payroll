package com.animesh.JobPortal.controllers;


import com.animesh.JobPortal.dto.JobResponseDto;
import com.animesh.JobPortal.dto.PaginationResponse;
import com.animesh.JobPortal.dto.UserResponseDto;
import com.animesh.JobPortal.service.AdminService;
import com.animesh.JobPortal.utils.GenericResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/admin")
@RequiredArgsConstructor
@PreAuthorize("hasAuthority('ADMIN')")
public class AdminController {

    private final AdminService adminService;

    @GetMapping("/candidates")
    public ResponseEntity<GenericResponse<PaginationResponse<UserResponseDto>>> getAllCandidates(
            @PageableDefault(size = 10) Pageable pageable
    ){
        return ResponseEntity.ok(GenericResponse.success(adminService.getAllCandidates(pageable)));
    }

    @GetMapping("/recruiters")
    public ResponseEntity<GenericResponse<PaginationResponse<UserResponseDto>>> getAllRecruiters(
            @PageableDefault(size = 10) Pageable pageable
    ){
        return ResponseEntity.ok(GenericResponse.success(adminService.getAllRecruiters(pageable)));
    }

    @GetMapping("/jobs")
    public ResponseEntity<GenericResponse<PaginationResponse<JobResponseDto>>> getAllJobs(
            @PageableDefault(size = 10) Pageable pageable) {
        return ResponseEntity.ok(GenericResponse.success(adminService.getAllJobs(pageable)));
    }

    @DeleteMapping("/users/{id}")
    public ResponseEntity<GenericResponse<String>> deleteUser(@PathVariable Long id) {
        adminService.deleteUser(id);
        return ResponseEntity.ok(GenericResponse.success("User deleted successfully"));
    }

    @DeleteMapping("/jobs/{id}")
    public ResponseEntity<GenericResponse<String >> deleteJob(@PathVariable Long id){
        adminService.deleteJob(id);
        return ResponseEntity.ok(GenericResponse.success("Job deleted successfully"));
    }


    @GetMapping("/export/candidates")
    public ResponseEntity<org.springframework.core.io.Resource> exportCandidates() {
        org.springframework.core.io.InputStreamResource file = new org.springframework.core.io.InputStreamResource(adminService.exportCandidates());
        return ResponseEntity.ok()
                .header(org.springframework.http.HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=candidates.xlsx")
                .contentType(org.springframework.http.MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
                .body(file);
    }

    @GetMapping("/export/recruiters")
    public ResponseEntity<org.springframework.core.io.Resource> exportRecruiters() {
        org.springframework.core.io.InputStreamResource file = new org.springframework.core.io.InputStreamResource(adminService.exportRecruiters());
        return ResponseEntity.ok()
                .header(org.springframework.http.HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=recruiters.xlsx")
                .contentType(org.springframework.http.MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
                .body(file);
    }

    @GetMapping("/export/applications")
    public ResponseEntity<org.springframework.core.io.Resource> exportApplications() {
        org.springframework.core.io.InputStreamResource file = new org.springframework.core.io.InputStreamResource(adminService.exportApplications());
        return ResponseEntity.ok()
                .header(org.springframework.http.HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=applications.xlsx")
                .contentType(org.springframework.http.MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
                .body(file);
    }
}
