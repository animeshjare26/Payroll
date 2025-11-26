package com.animesh.JobPortal.service;

import com.animesh.JobPortal.dto.BulkUploadListDto;
import com.animesh.JobPortal.dto.BulkUploadRecordDto;
import com.animesh.JobPortal.dto.BulkUploadResponseDto;
import com.animesh.JobPortal.dto.PaginationResponse;
import com.animesh.JobPortal.entity.BulkUpload;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.web.multipart.MultipartFile;

public interface BulkUploadService {

    BulkUploadResponseDto uploadFile(MultipartFile file, Long adminId);


    PaginationResponse<BulkUploadListDto> getBulkUploads(Pageable pageable);

    PaginationResponse<BulkUploadRecordDto> getBulkUploadRecords(Long bulkUploadId, Pageable pageable);

    BulkUpload getBulkUploadById(Long bulkUploadId);
}
