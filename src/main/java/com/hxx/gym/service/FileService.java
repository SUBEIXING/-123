package com.hxx.gym.service;

import com.hxx.gym.config.OssConfig;
import com.qcloud.cos.COSClient;
import com.qcloud.cos.model.ObjectMetadata;
import com.qcloud.cos.model.PutObjectRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.UUID;

@Service
public class FileService {
    
    @Autowired
    private COSClient cosClient;
    
    @Autowired
    private OssConfig ossConfig;
    
    @Value("${oss.urlPrefix}")
    private String urlPrefix;
    
    // 上传文件到腾讯云OSS
    public String uploadFile(MultipartFile file) throws IOException {
        // 生成唯一文件名
        String fileName = UUID.randomUUID().toString() + "-" + file.getOriginalFilename();
        
        // 创建PutObjectRequest对象
        PutObjectRequest putObjectRequest = new PutObjectRequest(
                ossConfig.getBucketName(), fileName, file.getInputStream(), new ObjectMetadata());
        
        // 设置缓存控制
        ObjectMetadata metadata = new ObjectMetadata();
        metadata.setCacheControl("max-age=31536000");
        putObjectRequest.setMetadata(metadata);
        
        // 上传文件
        cosClient.putObject(putObjectRequest);
        
        // 返回文件URL
        return urlPrefix + "/" + fileName;
    }
    
    // 删除腾讯云OSS上的文件
    public void deleteFile(String fileName) {
        // 提取文件名（从URL中）
        if (fileName.startsWith(urlPrefix)) {
            fileName = fileName.substring(urlPrefix.length() + 1);
        }
        // 删除文件
        cosClient.deleteObject(ossConfig.getBucketName(), fileName);
    }
}