package com.hxx.gym.ai.service.impl;

import com.hxx.gym.ai.service.AiService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.io.*;
import java.util.*;

@Service
public class AiServiceImpl implements AiService {

    @Autowired
    private RestTemplate restTemplate;

    @Value("${qwen.api-url:https://x7tjqyk9wv.coze.site/stream_run}")
    private String apiUrl;

    @Value("${qwen.api-key:eyJhbGciOiJSUzI1NiIsImtpZCI6ImE1NjEyMTQzLTBlNWQtNGU4NC1hZjY4LWZjMTRhOWJkN2YyNiJ9.eyJpc3MiOiJodHRwczovL2FwaS5jb3plLmNuIiwiYXVkIjpbIkR1MFIwWm5yOXVuT1g3SlQxbE1reGV3empwUzZCS0ZpIl0sImV4cCI6ODIxMDI2Njg3Njc5OSwiaWF0IjoxNzc2MDgxMzMyLCJzdWIiOiJzcGlmZmU6Ly9hcGkuY296ZS5jbi93b3JrbG9hZF9pZGVudGl0eS9pZDo3NjI4MjA0Nzk4OTI3NDM3ODc2Iiwic3JjIjoiaW5ib3VuZF9hdXRoX2FjY2Vzc190b2tlbl9pZDo3NjI4MjExMjM5MDQyMTU0NTM2In0.s7sSk-BeS_m7ON4KAFbpOY4B_RLe-pJwDDuS7YDyq6btr6BCm-iRNh3kboVwSbdFTueM6aOIU0Q164QdV1bfmsettuIO-iOctngNf3lBXaO6zeeZN62_FVTI_CBeWXAHLjJ8ci5vQcq4Xz45CKdNB_P2rXHt_arycDq66DOZ9XdD8AmR66RhdLTV759ugkvCYIDy1ywFJfbSY-K9lETuFLMLDbabztHHyeCGl7JIVjo3D2rWZNHR82P_rQ7alHWg4z2GR5ZtYjsHc2zTvCbQwRVAXUEW0IefTuQZx7bENRrlEyeCEiBcZ4UXYedp9Ffmi5kytmCerCgzPWEkr0f4uw}")
    private String apiKey;

    private final Map<String, List<Map<String, String>>> conversationHistory = new HashMap<>();

    @Override
    public Map<String, Object> chat(Map<String, Object> request) {
        String userMessage = (String) request.get("message");
        String sessionId = (String) request.getOrDefault("sessionId", "default");

        conversationHistory.putIfAbsent(sessionId, new ArrayList<>());
        List<Map<String, String>> history = conversationHistory.get(sessionId);

        history.add(Map.of("role", "user", "content", userMessage));

        Map<String, Object> response = callQwenApi(history);

        String assistantMessage = (String) response.get("content");
        history.add(Map.of("role", "assistant", "content", assistantMessage));

        if (history.size() > 20) {
            history.subList(0, 2).clear();
        }

        Map<String, Object> result = new HashMap<>();
        result.put("content", assistantMessage);
        result.put("sessionId", sessionId);

        return result;
    }

    @Override
    public Map<String, Object> getFitnessAdvice(Map<String, Object> request) {
        String prompt = "你是一位专业的健身教练，请根据以下信息给出健身建议：";
        if (request.containsKey("goal")) {
            prompt += "健身目标：" + request.get("goal") + "。";
        }
        if (request.containsKey("level")) {
            prompt += "健身水平：" + request.get("level") + "。";
        }

        List<Map<String, String>> messages = new ArrayList<>();
        messages.add(Map.of("role", "user", "content", prompt));

        return callQwenApi(messages);
    }

    @Override
    public Map<String, Object> getDietAdvice(Map<String, Object> request) {
        String prompt;
        
        if (request.containsKey("prompt") && request.get("prompt") != null) {
            prompt = request.get("prompt").toString();
        } else {
            StringBuilder sb = new StringBuilder();
            sb.append("你是一位专业的营养师，请根据以下信息给出饮食建议：\n");
            if (request.containsKey("goal")) {
                sb.append("- 健身目标：").append(request.get("goal")).append("\n");
            }
            if (request.containsKey("trainingPlan")) {
                sb.append("- 训练计划：").append(request.get("trainingPlan")).append("\n");
            }
            if (request.containsKey("preference")) {
                sb.append("- 饮食偏好：").append(request.get("preference")).append("\n");
            }
            
            sb.append("\n请返回JSON格式的饮食建议，包含：dailyCalories(每日热量), proteinIntake(蛋白质克数), carbohydrateIntake(碳水化合物克数), fatIntake(脂肪克数), adviceContent(详细建议文本)");
            prompt = sb.toString();
        }

        List<Map<String, String>> messages = new ArrayList<>();
        messages.add(Map.of("role", "user", "content", prompt));

        return callQwenApi(messages);
    }

    private Map<String, Object> callQwenApi(List<Map<String, String>> messages) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.set("Authorization", "Bearer " + apiKey);

        // 构建提示词
        StringBuilder prompt = new StringBuilder();
        for (Map<String, String> message : messages) {
            String role = message.get("role");
            String content = message.get("content");
            if (role.equals("user")) {
                prompt.append("用户：").append(content).append("\n");
            } else if (role.equals("assistant")) {
                prompt.append("助手：").append(content).append("\n");
            }
        }

        Map<String, Object> requestBody = new HashMap<>();
        requestBody.put("message", prompt.toString());

        HttpEntity<Map<String, Object>> entity = new HttpEntity<>(requestBody, headers);

        try {
            // 使用自定义的响应处理来处理流式响应
            String responseBody = restTemplate.execute(
                apiUrl,
                HttpMethod.POST,
                request -> {
                    request.getHeaders().putAll(entity.getHeaders());
                    try (OutputStream os = request.getBody()) {
                        new ObjectMapper().writeValue(os, entity.getBody());
                    }
                },
                response -> {
                    // 读取流式响应
                    StringBuilder sb = new StringBuilder();
                    try (BufferedReader reader = new BufferedReader(new InputStreamReader(response.getBody()))) {
                        String line;
                        while ((line = reader.readLine()) != null) {
                            // 处理 SSE 格式的响应
                            if (line.startsWith("data: ")) {
                                sb.append(line.substring(6));
                            }
                        }
                    }
                    return sb.toString();
                }
            );

            if (responseBody != null) {
                Map<String, Object> result = new HashMap<>();
                result.put("content", responseBody);
                return result;
            }
        } catch (Exception e) {
            e.printStackTrace();
            Map<String, Object> errorResult = new HashMap<>();
            errorResult.put("content", "AI服务暂时不可用：" + e.getMessage());
            return errorResult;
        }

        return Map.of("content", "抱歉，我现在无法回答您的问题。");
    }
}
