package com.animesh.JobPortal.controllers;

import com.animesh.JobPortal.dto.BulkUploadListDto;
import com.animesh.JobPortal.dto.BulkUploadRecordDto;
import com.animesh.JobPortal.dto.BulkUploadResponseDto;
import com.animesh.JobPortal.dto.PaginationResponse;
import com.animesh.JobPortal.entity.BulkUpload;
import com.animesh.JobPortal.service.BulkUploadService;
import com.animesh.JobPortal.utils.FileStorageUtil;
import com.animesh.JobPortal.utils.GenericResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/bulk-upload")
@RequiredArgsConstructor
@org.springframework.security.access.prepost.PreAuthorize("hasAuthority('ADMIN')")
public class BulkUploadController {

    private final BulkUploadService bulkUploadService;
    private final FileStorageUtil fileStorageUtil;


    @PostMapping("/recruiter")
    public ResponseEntity<GenericResponse<BulkUploadResponseDto>> uploadFile(
            @RequestParam("file")MultipartFile file,
            @RequestAttribute("userId") Long adminId
            ){

       BulkUploadResponseDto response =  bulkUploadService.uploadFile(file, adminId);
        return ResponseEntity.ok(GenericResponse.success(response));
    }


    @GetMapping
    public ResponseEntity<PaginationResponse<BulkUploadListDto>> getBulkUploads(
            @PageableDefault(size = 10) Pageable pageable) {

        return ResponseEntity.ok(bulkUploadService.getBulkUploads(pageable));
    }

    @GetMapping("/{bulkUploadId}/records")
    public ResponseEntity<GenericResponse<PaginationResponse<BulkUploadRecordDto>>>  getBulkUploadRecords(
            @PathVariable Long bulkUploadId,
            @PageableDefault(size = 10) Pageable pageable
    ){

       PaginationResponse<BulkUploadRecordDto> response = bulkUploadService.getBulkUploadRecords(bulkUploadId,pageable);

       return ResponseEntity.ok(GenericResponse.success(response));
    }


    @GetMapping("/{bulkUploadId}/download")
    public ResponseEntity<Resource> downloadFile(@PathVariable Long bulkUploadId){
        BulkUpload fileRecord =  bulkUploadService.getBulkUploadById(bulkUploadId);
        FileSystemResource resource = fileStorageUtil.loadFile(fileRecord.getFilePath());

        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=\"" + fileRecord.getFileName() + "\"")
                .body( resource);
    }
}
