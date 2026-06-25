package com.hxx.gym.training.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.util.UUID;

@Slf4j
@Service
public class FileService {

    @Value("${file.upload.dir:uploads/videos}")
    private String uploadDir;

    @Value("${file.upload.url-prefix:/uploads/videos}")
    private String urlPrefix;

    public String uploadFile(MultipartFile file) {
        log.info("上传视频文件: {}, 大小: {} bytes", file.getOriginalFilename(), file.getSize());

        String originalFileName = file.getOriginalFilename();
        String extension = "";
        if (originalFileName != null && originalFileName.contains(".")) {
            extension = originalFileName.substring(originalFileName.lastIndexOf("."));
            extension = extension.replaceAll("[^a-zA-Z0-9._-]", "");
        }
        String fileName = UUID.randomUUID().toString() + extension;

        File dir = new File(uploadDir);
        if (!dir.exists()) {
            dir.mkdirs();
        }

        try {
            File destFile = new File(uploadDir + File.separator + fileName);
            file.transferTo(destFile);
            String fileUrl = urlPrefix + "/" + fileName;
            log.info("视频文件上传成功: {}", fileUrl);
            return fileUrl;
        } catch (IOException e) {
            log.error("视频文件上传失败: {}", e.getMessage(), e);
            throw new RuntimeException("视频文件上传失败: " + e.getMessage());
        }
    }

    public void deleteFile(String fileUrl) {
        if (fileUrl == null || fileUrl.isEmpty()) {
            return;
        }
        try {
            String fileName = fileUrl.substring(fileUrl.lastIndexOf("/") + 1);
            File file = new File(uploadDir + File.separator + fileName);
            if (file.exists()) {
                file.delete();
                log.info("视频文件删除成功: {}", fileUrl);
            }
        } catch (Exception e) {
            log.warn("视频文件删除失败: {}", e.getMessage());
        }
    }
}