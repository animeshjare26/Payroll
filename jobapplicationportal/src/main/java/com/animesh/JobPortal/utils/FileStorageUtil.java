package com.animesh.JobPortal.utils;

import jakarta.annotation.Resource;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.FileSystemResource;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;

@Component
public class FileStorageUtil {


        @Value("${upload.folder}")
        private  String uploadFolder;

        public String saveFile(MultipartFile file, String folder) {

            String path = uploadFolder + "/" + folder + "/";
            File dir = new File(path);
            if (!dir.exists()) dir.mkdirs();

            String filePath = path + System.currentTimeMillis() + "_" + file.getOriginalFilename();

            try {
                file.transferTo(new File(filePath));
            } catch (Exception e) {
                e.printStackTrace();
                throw new RuntimeException("File saving failed!");
            }

            return filePath;
        }

        public FileSystemResource loadFile(String path) {

            File file = new File(path);

            if (!file.exists()){
                throw new RuntimeException("File not found");
            }
            return new FileSystemResource(file);

        }
    }


