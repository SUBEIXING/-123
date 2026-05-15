package com.hxx.gym.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.hxx.gym.entity.BodyData;
import com.hxx.gym.entity.FitnessGoal;
import com.hxx.gym.entity.TrainingPlan;
import com.hxx.gym.entity.TrainingPlanDetail;
import com.hxx.gym.repository.BodyDataRepository;
import com.hxx.gym.repository.FitnessGoalRepository;
import com.hxx.gym.repository.TrainingPlanDetailRepository;
import com.hxx.gym.repository.TrainingPlanRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.http.client.SimpleClientHttpRequestFactory;

import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
public class AITrainingPlanService {

    @Value("${ai.qwen.api-key:sk-7d8acf2cc4724e5d908222d8221e19f6}")
    private String apiKey;

    @Value("${ai.qwen.base-url:https://dashscope.aliyuncs.com/compatible-mode/v1/chat/completions}")
    private String baseUrl;

    @Autowired
    private TrainingPlanRepository trainingPlanRepository;

    @Autowired
    private TrainingPlanDetailRepository trainingPlanDetailRepository;

    @Autowired
    private BodyDataRepository bodyDataRepository;

    @Autowired
    private FitnessGoalRepository fitnessGoalRepository;

    @Autowired
    private ObjectMapper objectMapper;

    private final RestTemplate restTemplate;
    
    public AITrainingPlanService() {
        // 配置RestTemplate，增加超时时间
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(30000); // 连接超时30秒
        factory.setReadTimeout(60000);    // 读取超时60秒
        this.restTemplate = new RestTemplate(factory);
    }

    public TrainingPlan generateAIPlan(Long userId) {
        // 获取用户最新的身体数据
        List<BodyData> bodyDataList = bodyDataRepository.findByUserIdOrderByCreateTimeDesc(userId);
        if (bodyDataList.isEmpty()) {
            throw new RuntimeException("用户尚未录入身体数据");
        }
        BodyData latestBodyData = bodyDataList.get(0);

        // 获取用户的健身目标
        List<FitnessGoal> fitnessGoalList = fitnessGoalRepository.findTopByUserIdOrderByCreateTimeDesc(userId);
        FitnessGoal fitnessGoal = fitnessGoalList.isEmpty() ? null : fitnessGoalList.get(0);
        if (fitnessGoal == null) {
            throw new RuntimeException("用户尚未设置健身目标");
        }

        // 构建提示词
        String prompt = buildPrompt(latestBodyData, fitnessGoal);

        // 调用AI生成训练计划
        String aiResponse = callQwenAPI(prompt);

        // 解析AI响应并创建训练计划
        return parseAndCreatePlan(aiResponse, userId, latestBodyData, fitnessGoal);
    }

    private String buildPrompt(BodyData bodyData, FitnessGoal fitnessGoal) {
        return String.format(
            "请为以下用户生成一个详细的个性化健身训练计划，并以JSON格式返回：\n\n" +
            "用户身体数据：\n" +
            "- 身高：%.1f cm\n" +
            "- 体重：%.1f kg\n" +
            "- 体脂率：%.1f%%\n" +
            "- BMI：%.1f\n\n" +
            "健身目标：%s\n" +
            "目标体重：%.1f kg\n" +
            "目标体脂率：%.1f%%\n\n" +
            "请生成一个为期8-12周的训练计划，包含以下内容（JSON格式）：\n" +
            "{\n" +
            "  \"planName\": \"计划名称\",\n" +
            "  \"weekCount\": 周数,\n" +
            "  \"planDescription\": \"计划描述，包含生成时间和训练理念\",\n" +
            "  \"estimatedCalories\": \"每周预计消耗热量\",\n" +
            "  \"weeklySchedule\": [\n" +
            "    {\n" +
            "      \"dayOfWeek\": \"周一\",\n" +
            "      \"focusArea\": \"训练部位\",\n" +
            "      \"exercises\": [\n" +
            "        {\n" +
            "          \"name\": \"动作名称\",\n" +
            "          \"sets\": 组数,\n" +
            "          \"reps\": \"次数\",\n" +
            "          \"keyPoints\": \"动作要点和注意事项\",\n" +
            "          \"restTime\": \"休息时间\",\n" +
            "          \"difficulty\": \"难度等级(初级/中级/高级)\",\n" +
            "          \"targetMuscles\": \"目标肌群\"\n" +
            "        }\n" +
            "      ]\n" +
            "    }\n" +
            "  ]\n" +
            "}\n\n" +
            "要求：\n" +
            "1. 根据用户的BMI和健身目标定制训练内容\n" +
            "2. 每周至少安排3-5天训练\n" +
            "3. 每个训练日包含3-6个动作\n" +
            "4. 动作要点要详细，包含呼吸节奏、动作轨迹、常见错误等\n" +
            "5. 考虑用户的身体状况，避免过度训练\n" +
            "6. 计划要有渐进性，难度逐步提升",
            bodyData.getHeight(),
            bodyData.getWeight(),
            bodyData.getBodyFatRate(),
            calculateBMI(bodyData.getHeight(), bodyData.getWeight()),
            translateGoalType(fitnessGoal.getGoalType()),
            fitnessGoal.getTargetWeight(),
            fitnessGoal.getTargetBodyFatRate()
        );
    }

    private String callQwenAPI(String prompt) {
        try {
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.set("Authorization", "Bearer " + apiKey);

            Map<String, Object> message = new HashMap<>();
            message.put("role", "user");
            message.put("content", prompt);

            Map<String, Object> requestBody = new HashMap<>();
            requestBody.put("model", "qwen-turbo");
            requestBody.put("messages", List.of(message));
            requestBody.put("temperature", 0.7);
            requestBody.put("max_tokens", 4000);

            HttpEntity<Map<String, Object>> request = new HttpEntity<>(requestBody, headers);

            String response = restTemplate.postForObject(baseUrl, request, String.class);
            
            // 解析响应获取内容
            JsonNode rootNode = objectMapper.readTree(response);
            JsonNode choices = rootNode.get("choices");
            if (choices != null && choices.isArray() && choices.size() > 0) {
                JsonNode messageNode = choices.get(0).get("message");
                if (messageNode != null) {
                    return messageNode.get("content").asText();
                }
            }
            
            throw new RuntimeException("AI响应格式不正确");
        } catch (Exception e) {
            log.error("AI调用失败: {}", e.getMessage());
            throw new RuntimeException("AI生成训练计划失败: " + e.getMessage());
        }
    }

    private TrainingPlan parseAndCreatePlan(String aiResponse, Long userId, BodyData bodyData, FitnessGoal fitnessGoal) {
        try {
            // 清理AI响应，去除可能的markdown标记
            String cleanResponse = aiResponse.replaceAll("```json\\s*", "")
                                           .replaceAll("```\\s*", "")
                                           .trim();
            
            JsonNode rootNode = objectMapper.readTree(cleanResponse);
            
            // 创建训练计划
            TrainingPlan plan = new TrainingPlan();
            plan.setUserId(userId);
            // 计划名称加上生成日期
            String planName = rootNode.get("planName").asText();
            String dateSuffix = new java.text.SimpleDateFormat("_yyyyMMdd_HHmmss").format(new Date());
            plan.setPlanName(planName + dateSuffix);
            plan.setWeekCount(rootNode.get("weekCount").asInt());
            plan.setPlanDescription(rootNode.get("planDescription").asText());
            plan.setStatus("ACTIVE");
            plan.setCreateTime(new Date());
            plan.setUpdateTime(new Date());
            
            TrainingPlan savedPlan = trainingPlanRepository.save(plan);
            
            // 创建训练计划详情
            JsonNode weeklySchedule = rootNode.get("weeklySchedule");
            if (weeklySchedule != null && weeklySchedule.isArray()) {
                for (JsonNode dayNode : weeklySchedule) {
                    TrainingPlanDetail detail = new TrainingPlanDetail();
                    detail.setPlanId(savedPlan.getId());
                    detail.setDayOfWeek(parseDayOfWeek(dayNode.get("dayOfWeek").asText()));
                    
                    // 构建训练内容
                    StringBuilder contentBuilder = new StringBuilder();
                    contentBuilder.append("【训练重点】").append(dayNode.get("focusArea").asText()).append("\n\n");
                    
                    JsonNode exercises = dayNode.get("exercises");
                    if (exercises != null && exercises.isArray()) {
                        for (int i = 0; i < exercises.size(); i++) {
                            JsonNode exercise = exercises.get(i);
                            contentBuilder.append(i + 1).append(". ").append(exercise.get("name").asText()).append("\n");
                            contentBuilder.append("   组数：").append(exercise.get("sets").asInt()).append("组\n");
                            contentBuilder.append("   次数：").append(exercise.get("reps").asText()).append("\n");
                            contentBuilder.append("   休息时间：").append(exercise.get("restTime").asText()).append("\n");
                            contentBuilder.append("   难度：").append(exercise.get("difficulty").asText()).append("\n");
                            contentBuilder.append("   目标肌群：").append(exercise.get("targetMuscles").asText()).append("\n");
                            contentBuilder.append("   动作要点：").append(exercise.get("keyPoints").asText()).append("\n\n");
                        }
                    }
                    
                    detail.setExerciseContent(contentBuilder.toString());
                    detail.setCreateTime(new Date());
                    trainingPlanDetailRepository.save(detail);
                }
            }
            
            return savedPlan;
        } catch (Exception e) {
            log.error("解析AI响应失败: {}", e.getMessage());
            throw new RuntimeException("解析AI生成的训练计划失败: " + e.getMessage());
        }
    }

    private double calculateBMI(Double height, Double weight) {
        if (height == null || weight == null || height <= 0) {
            return 0;
        }
        double heightInMeters = height / 100.0;
        return weight / (heightInMeters * heightInMeters);
    }

    private String translateGoalType(String goalType) {
        switch (goalType) {
            case "WEIGHT_LOSS":
                return "减肥塑形";
            case "MUSCLE_GAIN":
                return "增肌";
            case "SHAPING":
                return "体型塑造";
            default:
                return "综合训练";
        }
    }

    private Integer parseDayOfWeek(String dayOfWeek) {
        switch (dayOfWeek) {
            case "周一":
                return 1;
            case "周二":
                return 2;
            case "周三":
                return 3;
            case "周四":
                return 4;
            case "周五":
                return 5;
            case "周六":
                return 6;
            case "周日":
                return 7;
            default:
                return 1;
        }
    }
}
