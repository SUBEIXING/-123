package com.hxx.gym.controller;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Slf4j
@Controller
@RequestMapping("/api/ai")
public class AIController {

    private final RestTemplate restTemplate = new RestTemplate();
    
    @Value("${ai.qwen.api-key:}")
    private String apiKey;
    
    @Value("${ai.qwen.base-url:https://dashscope.aliyuncs.com}")
    private String baseUrl;
    
    // 本地缓存，用于存储AI响应
    private final ConcurrentHashMap<String, CachedResponse> cache = new ConcurrentHashMap<>();
    private final long CACHE_EXPIRY_TIME = 3600000; // 缓存过期时间：1小时

    @PostMapping("/chat")
    @ResponseBody
    public ResponseEntity<?> chat(@RequestBody Map<String, Object> request) {
        log.info("收到AI请求: Model={}, Temperature={}, MaxTokens={}", 
                request.get("model"), request.get("temperature"), request.get("max_tokens"));
        
        // 检查API密钥是否配置
        if (apiKey == null || apiKey.isEmpty()) {
            log.error("AI API密钥未配置");
            return ResponseEntity.status(503).body(createErrorResponse("AI服务暂不可用", "API密钥未配置"));
        }
        
        try {
            // 检查请求参数
            if (request.get("model") == null || request.get("messages") == null) {
                log.warn("请求参数不完整");
                return ResponseEntity.status(400).body(createErrorResponse("请求参数不完整", "缺少model或messages参数"));
            }
            
            // 生成缓存键
            String cacheKey = generateCacheKey(request);
            
            // 检查缓存
            CachedResponse cachedResponse = cache.get(cacheKey);
            if (cachedResponse != null && !isCacheExpired(cachedResponse)) {
                log.debug("从缓存获取AI响应");
                return ResponseEntity.ok(cachedResponse.getResponse());
            }
            
            // 设置请求头
            HttpHeaders headers = new HttpHeaders();
            headers.set("Content-Type", "application/json");
            headers.set("Authorization", "Bearer " + apiKey);

            // 转换请求体为千问API格式
            Map<String, Object> qwenRequest = new HashMap<>();
            qwenRequest.put("model", request.get("model"));
            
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
            String apiUrl = baseUrl + "/api/v1/services/aigc/text-generation/generation";
            log.info("开始调用千问API: {}", apiUrl);
            
            long startTime = System.currentTimeMillis();
            
            ResponseEntity<Map> response = restTemplate.exchange(
                    apiUrl,
                    HttpMethod.POST,
                    entity,
                    Map.class
            );
            
            long endTime = System.currentTimeMillis();
            log.info("千问API调用完成，耗时: {}ms", (endTime - startTime));
            
            // 缓存响应
            cache.put(cacheKey, new CachedResponse(response.getBody(), System.currentTimeMillis()));
            
            // 清理过期缓存
            cleanupExpiredCache();
            
            return ResponseEntity.ok(response.getBody());
        } catch (RestClientException e) {
            log.error("调用AI API失败: {}", e.getMessage(), e);
            return ResponseEntity.status(500).body(createErrorResponse("调用AI API失败", e.getMessage()));
        } catch (Exception e) {
            log.error("AI请求处理异常: {}", e.getMessage(), e);
            return ResponseEntity.status(500).body(createErrorResponse("服务内部错误", e.getMessage()));
        }
    }
    
    private Map<String, Object> createErrorResponse(String error, String message) {
        Map<String, Object> errorResponse = new HashMap<>();
        errorResponse.put("error", error);
        errorResponse.put("message", message);
        errorResponse.put("service", "AI Chat");
        errorResponse.put("status", "unavailable");
        return errorResponse;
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
