package com.animesh.JobPortal.service.impl;

import com.animesh.JobPortal.dto.BulkUploadListDto;
import com.animesh.JobPortal.dto.BulkUploadRecordDto;
import com.animesh.JobPortal.dto.BulkUploadResponseDto;
import com.animesh.JobPortal.dto.PaginationResponse;
import com.animesh.JobPortal.entity.*;
import com.animesh.JobPortal.enums.BulkUploadStatus;
import com.animesh.JobPortal.enums.RecordStatus;
import com.animesh.JobPortal.exceptions.DataNotFoundException;
import com.animesh.JobPortal.repository.*;
import com.animesh.JobPortal.service.BulkUploadService;
import com.animesh.JobPortal.utils.ExcelParserUtil;
import com.animesh.JobPortal.utils.FileStorageUtil;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class BulkUploadServiceImpl implements BulkUploadService {

    private final BulkUploadRepository bulkUploadRepository;
    private final BulkUploadRecordRepository bulkUploadRecordRepository;
    private final UserRepository userRepository;
    private final FileStorageUtil fileStorageUtil;
    private final ExcelParserUtil excelParserUtil;
    private final ModelMapper modelMapper;
    private final RoleRepository roleRepository;
    private final UserRoleRepository userRoleRepository;

    @Value("${upload.folder}")
    private String uploadFolder;

    @Override
    @Transactional
    public BulkUploadResponseDto uploadFile(MultipartFile file, Long adminId) {


        String fileName = System.currentTimeMillis() + "_" + file.getOriginalFilename();
        String filePath;

        try {
            File directory = new File(uploadFolder);
            if (!directory.exists()) directory.mkdirs();

            filePath = uploadFolder + "/" + fileName;
            file.transferTo(new File(filePath));
        } catch (Exception e) {
            throw new RuntimeException("Unable to store uploaded file!", e);
        }


        BulkUpload bulkUpload = BulkUpload.builder()
                .fileName(fileName)
                .filePath(filePath)
                .uploadedBy(String.valueOf(adminId))
                .bulkUploadStatus(BulkUploadStatus.PROCESSING)
                .totalRecords(0L)
                .successCount(0L)
                .errorCount(0L)
                .build();

        bulkUpload = bulkUploadRepository.save(bulkUpload);


        List<Map<String, String>> rows = excelParserUtil.readExcel(filePath);

        long success = 0;
        long errors = 0;
        long rowNumber = 1;

        Role recruiterRole = roleRepository.findByNameIgnoreCaseAndIsActiveTrue("RECRUITER")
                .orElseThrow(() -> new DataNotFoundException("Recruiter role not found"));

        PasswordEncoder encoder = new BCryptPasswordEncoder();

        for (Map<String, String> row : rows) {
            BulkUploadRecord record = new BulkUploadRecord();
            record.setBulkUpload(bulkUpload);
            record.setRowNumber(rowNumber);
            record.setEmail(row.get("email"));
            record.setFirstName(row.get("firstName"));
            record.setLastName(row.get("lastName"));
            record.setCompanyName(row.get("companyName"));

            try {
                validateRow(row);

                // create user object
                User user = new User();
                user.setFirstName(row.get("firstName"));
                user.setLastName(row.get("lastName"));
                user.setEmail(row.get("email"));
                user.setCompanyName(row.get("companyName"));
                user.setIsActive(true);

                // generate default password
                String generatedPassword = UUID.randomUUID().toString().substring(0, 8);
                user.setPassword(encoder.encode(generatedPassword));

                userRepository.save(user);

                //assign user-role
                UserRole userRole = new UserRole();
                userRole.setUserId(user.getId());
                userRole.setRoleId(recruiterRole.getId());

                userRoleRepository.save(userRole);


                record.setStatus(RecordStatus.SUCCESS);
                success++;

            } catch (Exception ex) {
                record.setStatus(RecordStatus.ERROR);
                record.setErrorMessage(ex.getMessage());
                errors++;
            }

            bulkUploadRecordRepository.save(record);
            rowNumber++;
        }


        bulkUpload.setTotalRecords((long) rows.size());
        bulkUpload.setSuccessCount(success);
        bulkUpload.setErrorCount(errors);
        bulkUpload.setBulkUploadStatus(BulkUploadStatus.COMPLETED);

        bulkUploadRepository.save(bulkUpload);


        return BulkUploadResponseDto.builder()
                .bulkUploadId(bulkUpload.getId())
                .fileName(bulkUpload.getFileName())
                .status(bulkUpload.getBulkUploadStatus().name())
                .totalRecords(rows.size())
                .successCount(success)
                .errorCount(errors)
                .build();
    }

    @Override
    public PaginationResponse<BulkUploadListDto> getBulkUploads(Pageable pageable) {

        Page<BulkUpload> pageData = bulkUploadRepository.findAll(pageable);

        List<BulkUploadListDto> dtoList = pageData
                .map(upload -> modelMapper.map(upload, BulkUploadListDto.class))
                .getContent();

        return new PaginationResponse<>(
                dtoList,
                pageData.getNumber(),
                pageData.getSize(),
                pageData.getTotalElements(),
                pageData.getTotalPages(),
                pageData.isLast()
        );
    }

    @Override
    public PaginationResponse<BulkUploadRecordDto> getBulkUploadRecords(Long bulkUploadId, Pageable pageable) {

        BulkUpload upload = bulkUploadRepository.findById(bulkUploadId)
                .orElseThrow(() -> new DataNotFoundException("Bulk Upload not found"));


        Page<BulkUploadRecord> page = bulkUploadRecordRepository.findByBulkUploadId(bulkUploadId, pageable);

        Page<BulkUploadRecordDto> dtoPage = page.map(record -> modelMapper.map(record, BulkUploadRecordDto.class));

        return new PaginationResponse<>(
                dtoPage.getContent(),
                dtoPage.getNumber(),
                dtoPage.getSize(),
                dtoPage.getTotalElements(),
                dtoPage.getTotalPages(),
                dtoPage.isLast()
        );
    }

    @Override
    public BulkUpload getBulkUploadById(Long bulkUploadId) {
        return bulkUploadRepository.findById(bulkUploadId)
                .orElseThrow(() -> new DataNotFoundException("Bulk upload not found: " + bulkUploadId));

    }


    private void validateRow(Map<String, String> row) {
        if (row.get("email") == null || row.get("email").isBlank())
            throw new IllegalArgumentException("Email is required");

        if (!row.get("email").contains("@"))
            throw new IllegalArgumentException("Invalid email format");

        if (userRepository.existsByEmail(row.get("email")))
            throw new IllegalArgumentException("User already exists: " + row.get("email"));
    }


}

