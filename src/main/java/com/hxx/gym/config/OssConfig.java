package com.hxx.gym.config;

import com.qcloud.cos.COSClient;
import com.qcloud.cos.ClientConfig;
import com.qcloud.cos.auth.BasicCOSCredentials;
import com.qcloud.cos.auth.COSCredentials;
import com.qcloud.cos.region.Region;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OssConfig {
    
    @Value("${oss.secretId}")
    private String secretId;
    
    @Value("${oss.secretKey}")
    private String secretKey;
    
    @Value("${oss.region}")
    private String region;
    
    @Value("${oss.bucketName}")
    private String bucketName;
    
    @Bean
    public COSClient cosClient() {
        // 初始化用户身份信息(secretId, secretKey)
        COSCredentials cred = new BasicCOSCredentials(secretId, secretKey);
        // 设置bucket的区域, COS地域的简称请参照 https://cloud.tencent.com/document/product/436/6224
        ClientConfig clientConfig = new ClientConfig(new Region(region));
        // 生成cos客户端
        return new COSClient(cred, clientConfig);
    }
    
    // Getter方法，方便其他组件获取配置
    public String getBucketName() {
        return bucketName;
    }
    
    public String getRegion() {
        return region;
    }
}