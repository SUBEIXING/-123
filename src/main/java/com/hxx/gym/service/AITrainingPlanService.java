package com.hxx.gym.service;

import com.hxx.gym.entity.User;
import com.hxx.gym.entity.TrainingPlan;
import com.hxx.gym.repository.UserRepository;
import com.hxx.gym.repository.TrainingPlanRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

import java.util.*;

@Slf4j
@Service
public class AITrainingPlanService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private TrainingPlanRepository trainingPlanRepository;

    private final RestTemplate restTemplate = new RestTemplate();

    @Value("${ai.qwen.api-key:}")
    private String apiKey;

    @Value("${ai.qwen.base-url:https://dashscope.aliyuncs.com}")
    private String baseUrl;

    public TrainingPlan generatePersonalizedPlan(Long userId) {
        log.info("开始为用户{}生成个性化训练计划", userId);

        // 检查API密钥
        if (apiKey == null || apiKey.isEmpty()) {
            log.error("AI API密钥未配置，无法生成训练计划");
            throw new IllegalStateException("AI服务暂不可用，请联系管理员配置API密钥");
        }

        // 获取用户信息
        Optional<User> userOpt = userRepository.findById(userId);
        if (userOpt.isEmpty()) {
            log.error("用户{}不存在", userId);
            throw new IllegalArgumentException("用户不存在");
        }

        User user = userOpt.get();

        // 构建AI提示词
        String prompt = buildPrompt(user);
        log.debug("构建的提示词长度: {} 字符", prompt.length());

        try {
            // 调用AI生成计划
            String aiResponse = callAI(prompt);
            
            if (aiResponse == null || aiResponse.isEmpty()) {
                log.error("AI返回空响应");
                throw new RuntimeException("AI生成训练计划失败");
            }

            // 解析AI响应并创建训练计划
            TrainingPlan plan = parseAndCreatePlan(aiResponse, userId);
            
            // 保存训练计划
            TrainingPlan savedPlan = trainingPlanRepository.save(plan);
            log.info("用户{}的个性化训练计划生成成功，计划ID: {}", userId, savedPlan.getId());
            
            return savedPlan;
        } catch (RestClientException e) {
            log.error("调用AI API失败: {}", e.getMessage(), e);
            throw new RuntimeException("调用AI服务失败: " + e.getMessage());
        } catch (Exception e) {
            log.error("生成训练计划异常: {}", e.getMessage(), e);
            throw new RuntimeException("生成训练计划失败: " + e.getMessage());
        }
    }

    private String buildPrompt(User user) {
        StringBuilder prompt = new StringBuilder();
        prompt.append("请为以下用户生成一份个性化的健身训练计划：\n");
        prompt.append("用户信息：\n");
        prompt.append("- 用户名：").append(user.getUsername()).append("\n");
        prompt.append("- 角色：").append(user.getRole()).append("\n");
        
        // 添加其他用户信息（如果有）
        if (user.getAge() != null) {
            prompt.append("- 年龄：").append(user.getAge()).append("\n");
        }
        if (user.getGender() != null) {
            prompt.append("- 性别：").append(user.getGender()).append("\n");
        }
        if (user.getHeight() != null) {
            prompt.append("- 身高：").append(user.getHeight()).append("cm\n");
        }
        if (user.getWeight() != null) {
            prompt.append("- 体重：").append(user.getWeight()).append("kg\n");
        }

        prompt.append("\n训练目标：\n");
        prompt.append("请根据用户的基本信息，生成一份详细的训练计划，包括：\n");
        prompt.append("1. 训练目标（如增肌、减脂、塑形等）\n");
        prompt.append("2. 每周训练天数\n");
        prompt.append("3. 每次训练的具体内容（包括动作名称、组数、次数）\n");
        prompt.append("4. 训练注意事项\n");
        prompt.append("5. 营养建议\n");
        
        prompt.append("\n请以清晰、结构化的格式输出，便于解析。");
        
        return prompt.toString();
    }

    private String callAI(String prompt) {
        HttpHeaders headers = new HttpHeaders();
        headers.set("Content-Type", "application/json");
        headers.set("Authorization", "Bearer " + apiKey);

        Map<String, Object> requestBody = new HashMap<>();
        requestBody.put("model", "qwen-max");

        Map<String, Object> input = new HashMap<>();
        List<Map<String, String>> messages = new ArrayList<>();
        Map<String, String> message = new HashMap<>();
        message.put("role", "user");
        message.put("content", prompt);
        messages.add(message);
        input.put("messages", messages);
        requestBody.put("input", input);

        Map<String, Object> parameters = new HashMap<>();
        parameters.put("temperature", 0.7);
        parameters.put("max_tokens", 2000);
        requestBody.put("parameters", parameters);

        HttpEntity<Map<String, Object>> entity = new HttpEntity<>(requestBody, headers);

        String apiUrl = baseUrl + "/api/v1/services/aigc/text-generation/generation";
        
        log.info("调用AI API: {}", apiUrl);
        
        ResponseEntity<Map> response = restTemplate.exchange(
                apiUrl,
                HttpMethod.POST,
                entity,
                Map.class
        );

        if (response.getStatusCode().is2xxSuccessful()) {
            Map<String, Object> result = response.getBody();
            if (result != null && result.containsKey("output")) {
                Map<String, Object> output = (Map<String, Object>) result.get("output");
                if (output.containsKey("text")) {
                    return (String) output.get("text");
                }
            }
        }

        log.warn("AI API返回格式不符合预期: {}", response.getBody());
        return null;
    }

    private TrainingPlan parseAndCreatePlan(String aiResponse, Long userId) {
        TrainingPlan plan = new TrainingPlan();
        plan.setUserId(userId);
        plan.setPlanName("AI个性化训练计划");
        plan.setDescription(aiResponse);
        plan.setStartDate(new Date());
        
        // 设置结束日期为30天后
        Calendar calendar = Calendar.getInstance();
        calendar.add(Calendar.DATE, 30);
        plan.setEndDate(calendar.getTime());
        
        plan.setFrequency("每周3-4次");
        plan.setStatus("active");
        plan.setCreatedAt(new Date());
        plan.setUpdatedAt(new Date());

        return plan;
    }
}
