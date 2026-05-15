package com.hxx.gym.controller;

import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Controller
@RequestMapping("/api/ai")
public class AIController {

    private final RestTemplate restTemplate = new RestTemplate();
    private final String QWEN_API_URL = "https://dashscope.aliyuncs.com/api/v1/services/aigc/text-generation/generation";
    private final String API_KEY = "sk-7d8acf2cc4724e5d908222d8221e19f6";
    
    // 本地缓存，用于存储AI响应
    private final ConcurrentHashMap<String, CachedResponse> cache = new ConcurrentHashMap<>();
    private final long CACHE_EXPIRY_TIME = 3600000; // 缓存过期时间：1小时

    @PostMapping("/chat")
    @ResponseBody
    public ResponseEntity<?> chat(@RequestBody Map<String, Object> request) {
        System.out.println("=====================================");
        System.out.println("收到AI请求:");
        System.out.println("Model: " + request.get("model"));
        System.out.println("Temperature: " + request.get("temperature"));
        System.out.println("Max tokens: " + request.get("max_tokens"));
        System.out.println("=====================================");
        
        try {
            // 检查请求参数
            if (request.get("model") == null || request.get("messages") == null) {
                System.err.println("请求参数不完整");
                Map<String, Object> errorResponse = new HashMap<>();
                errorResponse.put("error", "请求参数不完整");
                return ResponseEntity.status(400).body(errorResponse);
            }
            
            // 生成缓存键
            String cacheKey = generateCacheKey(request);
            
            // 检查缓存
            CachedResponse cachedResponse = cache.get(cacheKey);
            if (cachedResponse != null && !isCacheExpired(cachedResponse)) {
                System.out.println("从缓存获取AI响应");
                return ResponseEntity.ok(cachedResponse.getResponse());
            }
            
            // 设置请求头
            HttpHeaders headers = new HttpHeaders();
            headers.set("Content-Type", "application/json");
            headers.set("Authorization", "Bearer " + API_KEY);

            // 转换请求体为千问API格式
            Map<String, Object> qwenRequest = new HashMap<>();
            qwenRequest.put("model", "qwen-max");
            
            // 构建input字段
            Map<String, Object> input = new HashMap<>();
            input.put("messages", request.get("messages"));
            qwenRequest.put("input", input);
            
            // 构建parameters字段
            Map<String, Object> parameters = new HashMap<>();
            parameters.put("temperature", request.get("temperature"));
            parameters.put("max_tokens", request.get("max_tokens"));
            qwenRequest.put("parameters", parameters);
            
            // 构建请求实体
            HttpEntity<Map<String, Object>> entity = new HttpEntity<>(qwenRequest, headers);

            // 调用千问API
            System.out.println("开始调用千问API...");
            
            long startTime = System.currentTimeMillis();
            
            ResponseEntity<Map> response = restTemplate.exchange(
                    QWEN_API_URL,
                    HttpMethod.POST,
                    entity,
                    Map.class
            );
            
            long endTime = System.currentTimeMillis();
            System.out.println("千问API调用完成，耗时: " + (endTime - startTime) + "ms");
            
            // 缓存响应
            cache.put(cacheKey, new CachedResponse(response.getBody(), System.currentTimeMillis()));
            
            // 清理过期缓存
            cleanupExpiredCache();
            
            return ResponseEntity.ok(response.getBody());
        } catch (Exception e) {
            System.err.println("=====================================");
            System.err.println("调用AI API失败:");
            System.err.println("错误类型: " + e.getClass().getName());
            System.err.println("错误消息: " + e.getMessage());
            System.err.println("=====================================");
            
            // 返回详细的错误信息
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("error", "调用AI API失败");
            errorResponse.put("message", e.getMessage());
            
            return ResponseEntity.status(500).body(errorResponse);
        }
    }
    
    // 生成缓存键
    private String generateCacheKey(Map<String, Object> request) {
        String messages = request.get("messages").toString();
        String temperature = request.get("temperature").toString();
        String maxTokens = request.get("max_tokens").toString();
        return "ai_cache:" + messages.hashCode() + ":" + temperature + ":" + maxTokens;
    }
    
    // 检查缓存是否过期
    private boolean isCacheExpired(CachedResponse cachedResponse) {
        return System.currentTimeMillis() - cachedResponse.getTimestamp() > CACHE_EXPIRY_TIME;
    }
    
    // 清理过期缓存
    private void cleanupExpiredCache() {
        cache.entrySet().removeIf(entry -> isCacheExpired(entry.getValue()));
    }
    
    // 缓存响应类
    private static class CachedResponse {
        private final Map<String, Object> response;
        private final long timestamp;
        
        public CachedResponse(Map<String, Object> response, long timestamp) {
            this.response = response;
            this.timestamp = timestamp;
        }
        
        public Map<String, Object> getResponse() {
            return response;
        }
        
        public long getTimestamp() {
            return timestamp;
        }
    }
}
