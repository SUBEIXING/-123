package com.hxx.gym.service;

import com.qcloud.cos.COSClient;
import com.qcloud.cos.ClientConfig;
import com.qcloud.cos.auth.BasicCOSCredentials;
import com.qcloud.cos.auth.COSCredentials;
import com.qcloud.cos.exception.CosClientException;
import com.qcloud.cos.exception.CosServiceException;
import com.qcloud.cos.model.PutObjectRequest;
import com.qcloud.cos.model.PutObjectResult;
import com.qcloud.cos.model.DeleteObjectRequest;
import com.qcloud.cos.region.Region;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.UUID;

@Slf4j
@Service
public class FileService {

    @Value("${oss.secretId:}")
    private String secretId;

    @Value("${oss.secretKey:}")
    private String secretKey;

    @Value("${oss.region:ap-beijing}")
    private String region;

    @Value("${oss.bucketName:}")
    private String bucketName;

    @Value("${oss.urlPrefix:}")
    private String urlPrefix;

    /**
     * 检查OSS配置是否完整
     */
    public boolean isOssConfigured() {
        return secretId != null && !secretId.isEmpty() 
            && secretKey != null && !secretKey.isEmpty() 
            && bucketName != null && !bucketName.isEmpty();
    }

    /**
     * 上传文件到腾讯云COS
     */
    public String uploadFile(MultipartFile file) {
        log.info("准备上传文件: {}, 大小: {} bytes", file.getOriginalFilename(), file.getSize());
        
        // 检查OSS配置
        if (!isOssConfigured()) {
            log.warn("OSS服务未配置，使用本地存储模式");
            return uploadFileLocal(file);
        }

        try {
            // 初始化COS客户端
            COSCredentials credentials = new BasicCOSCredentials(secretId, secretKey);
            ClientConfig clientConfig = new ClientConfig(new Region(region));
            COSClient cosClient = new COSClient(credentials, clientConfig);

            // 生成唯一文件名
            String originalFileName = file.getOriginalFilename();
            String extension = "";
            if (originalFileName != null && originalFileName.contains(".")) {
                extension = originalFileName.substring(originalFileName.lastIndexOf("."));
            }
            String key = "uploads/" + UUID.randomUUID().toString() + extension;

            // 将MultipartFile转换为File
            File tempFile = convertMultipartFileToFile(file);

            // 上传文件
            PutObjectRequest putObjectRequest = new PutObjectRequest(bucketName, key, tempFile);
            PutObjectResult result = cosClient.putObject(putObjectRequest);
            
            // 关闭客户端
            cosClient.shutdown();
            
            // 删除临时文件
            tempFile.delete();

            // 构建文件URL
            String fileUrl = buildFileUrl(key);
            log.info("文件上传成功: {}", fileUrl);
            
            return fileUrl;
        } catch (CosServiceException e) {
            log.error("COS服务异常: {}", e.getMessage(), e);
            throw new RuntimeException("文件上传失败: " + e.getMessage());
        } catch (CosClientException e) {
            log.error("COS客户端异常: {}", e.getMessage(), e);
            throw new RuntimeException("文件上传失败: " + e.getMessage());
        } catch (IOException e) {
            log.error("文件处理异常: {}", e.getMessage(), e);
            throw new RuntimeException("文件上传失败: " + e.getMessage());
        }
    }

    /**
     * 删除腾讯云COS上的文件
     */
    public void deleteFile(String fileUrl) {
        log.info("准备删除文件: {}", fileUrl);
        
        // 检查OSS配置
        if (!isOssConfigured()) {
            log.warn("OSS服务未配置，跳过删除");
            return;
        }

        try {
            // 从URL中提取文件key
            String key = extractKeyFromUrl(fileUrl);
            
            if (key == null || key.isEmpty()) {
                log.warn("无法从URL中提取文件key: {}", fileUrl);
                return;
            }

            // 初始化COS客户端
            COSCredentials credentials = new BasicCOSCredentials(secretId, secretKey);
            ClientConfig clientConfig = new ClientConfig(new Region(region));
            COSClient cosClient = new COSClient(credentials, clientConfig);

            // 删除文件
            DeleteObjectRequest deleteObjectRequest = new DeleteObjectRequest(bucketName, key);
            cosClient.deleteObject(deleteObjectRequest);
            
            // 关闭客户端
            cosClient.shutdown();
            
            log.info("文件删除成功: {}", fileUrl);
        } catch (CosServiceException e) {
            log.error("COS服务异常: {}", e.getMessage(), e);
            throw new RuntimeException("文件删除失败: " + e.getMessage());
        } catch (CosClientException e) {
            log.error("COS客户端异常: {}", e.getMessage(), e);
            throw new RuntimeException("文件删除失败: " + e.getMessage());
        }
    }

    /**
     * 本地存储模式上传文件（当OSS未配置时使用）
     */
    private String uploadFileLocal(MultipartFile file) {
        try {
            // 生成唯一文件名
            String originalFileName = file.getOriginalFilename();
            String extension = "";
            if (originalFileName != null && originalFileName.contains(".")) {
                extension = originalFileName.substring(originalFileName.lastIndexOf("."));
            }
            String fileName = UUID.randomUUID().toString() + extension;
            
            // 定义本地存储路径
            String uploadDir = "uploads/";
            File dir = new File(uploadDir);
            if (!dir.exists()) {
                dir.mkdirs();
            }
            
            // 保存文件
            File destFile = new File(uploadDir + fileName);
            file.transferTo(destFile);
            
            // 返回本地访问路径
            String fileUrl = "/uploads/" + fileName;
            log.info("文件本地存储成功: {}", fileUrl);
            
            return fileUrl;
        } catch (IOException e) {
            log.error("本地文件存储失败: {}", e.getMessage(), e);
            throw new RuntimeException("文件上传失败: " + e.getMessage());
        }
    }

    /**
     * 将MultipartFile转换为File
     */
    private File convertMultipartFileToFile(MultipartFile file) throws IOException {
        File tempFile = File.createTempFile("upload_", null);
        try (FileOutputStream fos = new FileOutputStream(tempFile)) {
            fos.write(file.getBytes());
        }
        return tempFile;
    }

    /**
     * 构建文件URL
     */
    private String buildFileUrl(String key) {
        if (urlPrefix != null && !urlPrefix.isEmpty()) {
            return urlPrefix + "/" + key;
        }
        // 默认使用腾讯云COS的标准URL格式
        return "https://" + bucketName + ".cos." + region + ".myqcloud.com/" + key;
    }

    /**
     * 从URL中提取文件key
     */
    private String extractKeyFromUrl(String fileUrl) {
        if (fileUrl == null || fileUrl.isEmpty()) {
            return null;
        }
        
        // 如果URL包含bucket域名，提取key部分
        if (urlPrefix != null && !urlPrefix.isEmpty() && fileUrl.startsWith(urlPrefix)) {
            return fileUrl.substring(urlPrefix.length() + 1);
        }
        
        // 尝试从标准COS URL提取
        String pattern = ".cos." + region + ".myqcloud.com/";
        int index = fileUrl.indexOf(pattern);
        if (index > 0) {
            return fileUrl.substring(index + pattern.length());
        }
        
        // 返回URL中的路径部分
        int lastSlash = fileUrl.lastIndexOf("/");
        if (lastSlash > 0 && lastSlash < fileUrl.length() - 1) {
            return "uploads/" + fileUrl.substring(lastSlash + 1);
        }
        
        return null;
    }
}
