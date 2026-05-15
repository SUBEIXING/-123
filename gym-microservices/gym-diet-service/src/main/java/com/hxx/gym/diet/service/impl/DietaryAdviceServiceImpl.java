package com.hxx.gym.diet.service.impl;

import com.hxx.gym.diet.entity.DietaryAdvice;
import com.hxx.gym.diet.mapper.DietaryAdviceMapper;
import com.hxx.gym.diet.service.DietaryAdviceService;
import com.hxx.gym.diet.service.DietPreferenceService;
import com.hxx.gym.diet.entity.DietPreference;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.http.client.SimpleClientHttpRequestFactory;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.http.*;
import org.springframework.web.client.RestTemplate;
import com.hxx.gym.common.aop.Log;
import com.hxx.gym.common.aop.DistributedLock;

@Service
public class DietaryAdviceServiceImpl implements DietaryAdviceService {

    @Autowired
    private DietaryAdviceMapper dietaryAdviceMapper;

    @Autowired
    private DietPreferenceService preferenceService;

    @Value("${ai.api.key}")
    private String aiApiKey;

    @Value("${ai.api.url}")
    private String aiApiUrl;
    
    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper;
    
    public DietaryAdviceServiceImpl() {
        // 创建一个设置了超时时间的RestTemplate
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(5000); // 连接超时时间5秒
        factory.setReadTimeout(5000); // 读取超时时间5秒
        this.restTemplate = new RestTemplate(factory);
        this.objectMapper = new ObjectMapper();
    }

    @Log("Generate diet advice")
    @DistributedLock(key = "'dietAdvice:' + #advice.userId", waitTime = 5, leaseTime = 30)
    @Override
    public DietaryAdvice generateAdvice(DietaryAdvice advice) {
        System.out.println("生成饮食建议，用户ID: " + advice.getUserId());
        
        // 获取用户饮食偏好
        DietPreference preference = preferenceService.getPreferenceByUserId(advice.getUserId());
        System.out.println("用户饮食偏好: " + preference);
        
        // 调用AI智能体生成饮食建议
        String aiAdvice = callAIAdviceGenerator(advice, preference);
        System.out.println("AI生成的饮食建议: " + aiAdvice);
        
        // 设置饮食建议内容
        advice.setAdviceContent(aiAdvice);
        advice.setCreateTime(new Date());
        advice.setUpdateTime(new Date());
        
        // 设置营养成分字段
        String goalType = advice.getGoalType();
        if (Objects.equals(goalType, "WEIGHT_LOSS")) {
            advice.setDailyCalories(1900);
            advice.setProteinIntake(75.0);
            advice.setCarbohydrateIntake(225.0);
            advice.setFatIntake(45.0);
        } else if (Objects.equals(goalType, "MUSCLE_GAIN")) {
            advice.setDailyCalories(2900);
            advice.setProteinIntake(165.0);
            advice.setCarbohydrateIntake(375.0);
            advice.setFatIntake(75.0);
        } else {
            advice.setDailyCalories(2300);
            advice.setProteinIntake(90.0);
            advice.setCarbohydrateIntake(275.0);
            advice.setFatIntake(55.0);
        }
        
        // 保存到数据库
        dietaryAdviceMapper.insert(advice);
        System.out.println("饮食建议保存成功");
        
        return advice;
    }

    @Override
    public DietaryAdvice getLatestAdvice(Long userId) {
        System.out.println("查询用户最新饮食建议，用户ID: " + userId);
        DietaryAdvice advice = dietaryAdviceMapper.findLatestByUserId(userId);
        System.out.println("查询结果: " + advice);
        
        // 如果没有找到建议，创建一个默认的
        if (advice == null) {
            System.out.println("没有找到建议，创建默认建议");
            advice = new DietaryAdvice();
            advice.setUserId(userId);
            advice.setGoalType("SHAPING");
            setDefaultAdvice(advice, "SHAPING");
            advice.setCreateTime(new Date());
            advice.setUpdateTime(new Date());
            dietaryAdviceMapper.insert(advice);
            System.out.println("创建并插入默认建议成功");
        }
        
        return advice;
    }

    @Override
    public DietaryAdvice getAdviceById(Long id) {
        return dietaryAdviceMapper.selectById(id);
    }

    @Override
    public void deleteAdvice(Long id) {
        dietaryAdviceMapper.deleteById(id);
    }

    @Override
    public List<DietaryAdvice> getAdviceList(Long userId) {
        return dietaryAdviceMapper.findByUserId(userId);
    }

    private String callAIAdviceGenerator(DietaryAdvice advice, DietPreference preference) {
        // 构建请求参数
        Map<String, Object> params = new HashMap<>();
        params.put("userId", advice.getUserId());
        params.put("goalType", advice.getGoalType());
        params.put("trainingPlan", advice.getTrainingPlan());
        
        if (preference != null) {
            params.put("dietType", preference.getDietType());
            params.put("cuisinePreference", preference.getCuisinePreference());
            params.put("allergies", preference.getAllergies());
            params.put("dislikeFoods", preference.getDislikeFoods());
            params.put("isVegetarian", preference.getIsVegetarian());
            params.put("mealsPerDay", preference.getMealsPerDay());
            params.put("snacksPreference", preference.getSnacksPreference());
            params.put("hydrationGoal", preference.getHydrationGoal());
        }
        
        // 调用千问API生成饮食建议
        return callQwenAI(params);
    }

    private String callQwenAI(Map<String, Object> params) {
        try {
            // 构建提示词
            StringBuilder promptBuilder = new StringBuilder();
            promptBuilder.append("你是专业营养师，请根据用户信息，严格只生成详细的饮食建议，不要任何多余解释、不要闲聊、不要开场白、不要结束语。只输出结果。\n");
            promptBuilder.append("用户信息：\n");
            promptBuilder.append("目标：").append(params.get("goalType")).append("\n");
            
            if (params.containsKey("dietType")) {
                promptBuilder.append("饮食类型：").append(params.get("dietType")).append("\n");
            }
            if (params.containsKey("cuisinePreference")) {
                promptBuilder.append("菜系偏好：").append(params.get("cuisinePreference")).append("\n");
            }
            if (params.containsKey("allergies")) {
                promptBuilder.append("过敏食物：").append(params.get("allergies")).append("\n");
            }
            if (params.containsKey("dislikeFoods")) {
                promptBuilder.append("不喜欢的食物：").append(params.get("dislikeFoods")).append("\n");
            }
            if (params.containsKey("isVegetarian")) {
                promptBuilder.append("是否素食：").append(params.get("isVegetarian")).append("\n");
            }
            if (params.containsKey("mealsPerDay")) {
                promptBuilder.append("每日餐数：").append(params.get("mealsPerDay")).append("\n");
            }
            if (params.containsKey("snacksPreference")) {
                promptBuilder.append("零食偏好：").append(params.get("snacksPreference")).append("\n");
            }
            if (params.containsKey("hydrationGoal")) {
                promptBuilder.append(" hydrationGoal：").append(params.get("hydrationGoal")).append("\n");
            }
            
            promptBuilder.append("\n请严格按下面格式输出：\n\n");
            promptBuilder.append("【每日卡路里】\n");
            promptBuilder.append("【蛋白质】\n");
            promptBuilder.append("【碳水化合物】\n");
            promptBuilder.append("【脂肪】\n");
            promptBuilder.append("【详细建议】\n");
            promptBuilder.append("早餐：\n");
            promptBuilder.append("午餐：\n");
            promptBuilder.append("晚餐：\n");
            promptBuilder.append("加餐：\n");
            
            String prompt = promptBuilder.toString();
            System.out.println("生成的AI指令：" + prompt);
            
            // 构建请求体（千问API格式）
            Map<String, Object> requestBody = new HashMap<>();
            requestBody.put("model", "qwen-turbo"); // 千问模型
            requestBody.put("messages", Arrays.asList(
                new HashMap<String, String>() {{ put("role", "user"); put("content", prompt); }}
            ));
            requestBody.put("stream", true);
            
            // 设置请求头
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.set("Authorization", "Bearer " + aiApiKey);
            
            // 发送请求
            HttpEntity<Map<String, Object>> entity = new HttpEntity<>(requestBody, headers);
            
            // 使用自定义的响应处理来处理流式响应
            String responseBody = restTemplate.execute(
                aiApiUrl,
                HttpMethod.POST,
                request -> {
                    request.getHeaders().putAll(entity.getHeaders());
                    try (OutputStream os = request.getBody()) {
                        objectMapper.writeValue(os, entity.getBody());
                    }
                },
                response -> {
                    // 读取流式响应
                    StringBuilder answerBuilder = new StringBuilder();
                    try (BufferedReader reader = new BufferedReader(new InputStreamReader(response.getBody()))) {
                        String line;
                        while ((line = reader.readLine()) != null) {
                            // 处理 SSE 格式的响应
                            if (line.startsWith("data: ")) {
                                String data = line.substring(6);
                                
                                // 检查是否是结束标记
                                if (data.equals("[DONE]")) {
                                    break;
                                }
                                
                                // 尝试解析JSON
                                try {
                                    JsonNode rootNode = objectMapper.readTree(data);
                                    if (rootNode.has("choices")) {
                                        JsonNode choicesNode = rootNode.get("choices");
                                        if (choicesNode.isArray() && choicesNode.size() > 0) {
                                            JsonNode choiceNode = choicesNode.get(0);
                                            if (choiceNode.has("delta")) {
                                                JsonNode deltaNode = choiceNode.get("delta");
                                                if (deltaNode.has("content")) {
                                                    String content = deltaNode.get("content").asText();
                                                    answerBuilder.append(content);
                                                }
                                            }
                                        }
                                    }
                                } catch (Exception e) {
                                    // 忽略解析错误
                                }
                            }
                        }
                    } catch (Exception e) {
                        // 忽略读取错误
                    }
                    return answerBuilder.toString();
                }
            );
            
            // 处理响应
            if (responseBody != null) {
                String answer = responseBody.trim();
                System.out.println("AI生成的饮食建议：" + answer);
                
                // 确保字符串长度合理
                if (answer.length() > 5000) {
                    answer = answer.substring(0, 5000) + "...";
                }
                
                return answer;
            }
            
            // 如果没有得到响应，返回默认建议
            return generateDefaultAdvice((String) params.get("goalType"));
        } catch (Exception e) {
            e.printStackTrace();
            System.out.println("调用千问API失败: " + e.getMessage());
            // 如果调用失败，返回默认的饮食建议
            return generateDefaultAdvice((String) params.get("goalType"));
        }
    }

    private String generateDefaultAdvice(String goalType) {
        // 默认的饮食建议
        StringBuilder advice = new StringBuilder();
        
        if (Objects.equals(goalType, "WEIGHT_LOSS")) {
            advice.append("【每日卡路里】1800-2000千卡\n");
            advice.append("【蛋白质】70-80克\n");
            advice.append("【碳水化合物】200-250克\n");
            advice.append("【脂肪】40-50克\n");
            advice.append("【详细建议】\n");
            advice.append("早餐：\n");
            advice.append("- 燕麦粥（50克干燕麦）+ 蓝莓（100克）+ 杏仁（10颗）\n");
            advice.append("- 水煮蛋（2个）+ 全麦吐司（1片）\n");
            advice.append("午餐：\n");
            advice.append("- 烤鸡胸肉（120克）+ 糙米饭（100克）+ 清蒸西兰花（150克）\n");
            advice.append("- 金枪鱼沙拉（金枪鱼80克 + 混合蔬菜200克 + 橄榄油1茶匙）\n");
            advice.append("晚餐：\n");
            advice.append("- 烤三文鱼（100克）+ 烤蔬菜（200克）+ 红薯（80克）\n");
            advice.append("- 豆腐炒青菜（豆腐100克 + 青菜200克）+ 小米粥（50克）\n");
            advice.append("加餐：\n");
            advice.append("- 苹果（1个）+ 希腊酸奶（100克）\n");
            advice.append("- 胡萝卜条（100克）+ 鹰嘴豆泥（30克）\n");
        } else if (Objects.equals(goalType, "MUSCLE_GAIN")) {
            advice.append("【每日卡路里】2800-3000千卡\n");
            advice.append("【蛋白质】150-180克\n");
            advice.append("【碳水化合物】350-400克\n");
            advice.append("【脂肪】70-80克\n");
            advice.append("【详细建议】\n");
            advice.append("早餐：\n");
            advice.append("- 蛋白质奶昔（乳清蛋白30克 + 香蕉1根 + 牛奶200毫升）\n");
            advice.append("- 全麦吐司（3片）+ 花生酱（2汤匙）+ 水煮蛋（3个）\n");
            advice.append("午餐：\n");
            advice.append("- 烤牛肉（150克）+ 糙米饭（150克）+ 烤蔬菜（200克）\n");
            advice.append("- 鸡肉三明治（鸡胸肉120克 + 全麦面包2片 + 蔬菜）+ 水果（1个）\n");
            advice.append("晚餐：\n");
            advice.append("- 烤鸡胸肉（150克）+ 甜 potato（150克）+ 清蒸芦笋（200克）\n");
            advice.append("- 三文鱼（120克）+ 糙米（150克）+ 炒青菜（200克）\n");
            advice.append("加餐：\n");
            advice.append("- 蛋白质棒（1根）+ 酸奶（200克）\n");
            advice.append("- 坚果（30克）+ 水果（1个）\n");
        } else {
            advice.append("【每日卡路里】2200-2400千卡\n");
            advice.append("【蛋白质】80-100克\n");
            advice.append("【碳水化合物】250-300克\n");
            advice.append("【脂肪】50-60克\n");
            advice.append("【详细建议】\n");
            advice.append("早餐：\n");
            advice.append("- 全麦燕麦粥（50克）+ 水果（1个）+ 坚果（10颗）\n");
            advice.append("- 水煮蛋（2个）+ 全麦吐司（2片）+ 牛油果（1/2个）\n");
            advice.append("午餐：\n");
            advice.append("- 烤鸡胸肉（120克）+ 糙米（100克）+ 混合蔬菜（200克）\n");
            advice.append("- 沙拉（混合蔬菜200克 +  grilled chicken 100克 + 橄榄油1茶匙）\n");
            advice.append("晚餐：\n");
            advice.append("- 烤鱼（120克）+ 烤蔬菜（200克）+ 红薯（100克）\n");
            advice.append("- 豆腐炒蔬菜（豆腐100克 + 蔬菜200克）+ 小米粥（50克）\n");
            advice.append("加餐：\n");
            advice.append("- 希腊酸奶（150克）+ 蓝莓（50克）\n");
            advice.append("- 胡萝卜条（100克）+ 鹰嘴豆泥（30克）\n");
        }
        
        return advice.toString();
    }

    private void setDefaultAdvice(DietaryAdvice advice, String goalType) {
        if (Objects.equals(goalType, "WEIGHT_LOSS")) {
            advice.setDailyCalories(1900);
            advice.setProteinIntake(75.0);
            advice.setCarbohydrateIntake(225.0);
            advice.setFatIntake(45.0);
            advice.setAdviceContent("【每日卡路里】1800-2000千卡\n【蛋白质】70-80克\n【碳水化合物】200-250克\n【脂肪】40-50克\n【详细建议】\n早餐：\n- 燕麦粥（50克干燕麦）+ 蓝莓（100克）+ 杏仁（10颗）\n- 水煮蛋（2个）+ 全麦吐司（1片）\n午餐：\n- 烤鸡胸肉（120克）+ 糙米饭（100克）+ 清蒸西兰花（150克）\n- 金枪鱼沙拉（金枪鱼80克 + 混合蔬菜200克 + 橄榄油1茶匙）\n晚餐：\n- 烤三文鱼（100克）+ 烤蔬菜（200克）+ 红薯（80克）\n- 豆腐炒青菜（豆腐100克 + 青菜200克）+ 小米粥（50克）\n加餐：\n- 苹果（1个）+ 希腊酸奶（100克）\n- 胡萝卜条（100克）+ 鹰嘴豆泥（30克）");
        } else if (Objects.equals(goalType, "MUSCLE_GAIN")) {
            advice.setDailyCalories(2900);
            advice.setProteinIntake(165.0);
            advice.setCarbohydrateIntake(375.0);
            advice.setFatIntake(75.0);
            advice.setAdviceContent("【每日卡路里】2800-3000千卡\n【蛋白质】150-180克\n【碳水化合物】350-400克\n【脂肪】70-80克\n【详细建议】\n早餐：\n- 蛋白质奶昔（乳清蛋白30克 + 香蕉1根 + 牛奶200毫升）\n- 全麦吐司（3片）+ 花生酱（2汤匙）+ 水煮蛋（3个）\n午餐：\n- 烤牛肉（150克）+ 糙米饭（150克）+ 烤蔬菜（200克）\n- 鸡肉三明治（鸡胸肉120克 + 全麦面包2片 + 蔬菜）+ 水果（1个）\n晚餐：\n- 烤鸡胸肉（150克）+ 甜 potato（150克）+ 清蒸芦笋（200克）\n- 三文鱼（120克）+ 糙米（150克）+ 炒青菜（200克）\n加餐：\n- 蛋白质棒（1根）+ 酸奶（200克）\n- 坚果（30克）+ 水果（1个）");
        } else {
            advice.setDailyCalories(2300);
            advice.setProteinIntake(90.0);
            advice.setCarbohydrateIntake(275.0);
            advice.setFatIntake(55.0);
            advice.setAdviceContent("【每日卡路里】2200-2400千卡\n【蛋白质】80-100克\n【碳水化合物】250-300克\n【脂肪】50-60克\n【详细建议】\n早餐：\n- 全麦燕麦粥（50克）+ 水果（1个）+ 坚果（10颗）\n- 水煮蛋（2个）+ 全麦吐司（2片）+ 牛油果（1/2个）\n午餐：\n- 烤鸡胸肉（120克）+ 糙米（100克）+ 混合蔬菜（200克）\n- 沙拉（混合蔬菜200克 +  grilled chicken 100克 + 橄榄油1茶匙）\n晚餐：\n- 烤鱼（120克）+ 烤蔬菜（200克）+ 红薯（100克）\n- 豆腐炒蔬菜（豆腐100克 + 蔬菜200克）+ 小米粥（50克）\n加餐：\n- 希腊酸奶（150克）+ 蓝莓（50克）\n- 胡萝卜条（100克）+ 鹰嘴豆泥（30克）");
        }
    }
}