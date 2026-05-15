package com.hxx.gym.training.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.http.client.SimpleClientHttpRequestFactory;

import java.io.*;
import java.util.*;

@Service
public class AIService {

    @Value("${ai.api.key:sk-7d8acf2cc4724e5d908222d8221e19f6}")
    private String apiKey;

    @Value("${ai.api.url:https://ark.cn-beijing.volces.com/api/v3/chat/completions}")
    private String apiUrl;

    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper;

    public AIService() {
        // 创建一个设置了超时时间的RestTemplate
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(5000); // 连接超时时间5秒
        factory.setReadTimeout(5000); // 读取超时时间5秒
        this.restTemplate = new RestTemplate(factory);
        this.objectMapper = new ObjectMapper();
    }

    public String generateTrainingPlan(String goalType, String dayName, int dayOfWeek) {
        try {
            // 构建提示词
            String prompt = buildPrompt(goalType, dayName, dayOfWeek);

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
            headers.set("Authorization", "Bearer " + apiKey);

            // 发送请求
            HttpEntity<Map<String, Object>> entity = new HttpEntity<>(requestBody, headers);
            
            // 使用自定义的响应处理来处理流式响应
            String responseBody = restTemplate.execute(
                apiUrl,
                HttpMethod.POST,
                request -> {
                    request.getHeaders().putAll(entity.getHeaders());
                    try (OutputStream os = request.getBody()) {
                        objectMapper.writeValue(os, entity.getBody());
                    }
                },
                response -> {
                    // 读取流式响应
                    StringBuilder sb = new StringBuilder();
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
                                sb.append(data);
                            }
                        }
                    } catch (Exception e) {
                        // 忽略读取错误
                    }
                    // 如果没有找到完整的计划，返回拼接的answer
                    String completeAnswer = answerBuilder.toString();
                    if (!completeAnswer.isEmpty()) {
                        return completeAnswer;
                    }
                    return sb.toString();
                }
            );

            // 解析响应
            if (responseBody != null) {
                return responseBody;
            }

            return generateFallbackPlan(goalType, dayName, dayOfWeek);

        } catch (Exception e) {
            System.out.println("AI接口调用失败: " + e.getMessage());
            return generateFallbackPlan(goalType, dayName, dayOfWeek);
        }
    }

    public String generateCompletePlan(String height, String weight, String fitnessGoal) {
        try {
            // 构建完整的提示词
            String prompt = "你是专业健身教练+营养师，请根据用户信息，严格只生成【训练计划】和【饮食计划】，不要任何多余解释、不要闲聊、不要开场白、不要结束语。只输出结果。\n"
                    + "用户信息：\n"
                    + "身高：" + height + "cm\n"
                    + "体重：" + weight + "kg\n"
                    + "目标：" + fitnessGoal + "\n\n"
                    + "请严格按下面格式输出，并且内容要更加详细：\n\n"
                    + "【训练计划】\n"
                    + "周一：\n"
                    + "周二：\n"
                    + "周三：\n"
                    + "周四：\n"
                    + "周五：\n"
                    + "周六：\n"
                    + "周日：\n\n"
                    + "【饮食计划】\n"
                    + "早餐：\n"
                    + "午餐：\n"
                    + "晚餐：\n"
                    + "加餐：\n";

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
            headers.set("Authorization", "Bearer " + apiKey);

            // 发送请求
            HttpEntity<Map<String, Object>> entity = new HttpEntity<>(requestBody, headers);
            
            // 使用自定义的响应处理来处理流式响应
            String responseBody = restTemplate.execute(
                apiUrl,
                HttpMethod.POST,
                request -> {
                    request.getHeaders().putAll(entity.getHeaders());
                    try (OutputStream os = request.getBody()) {
                        objectMapper.writeValue(os, entity.getBody());
                    }
                },
                response -> {
                    // 读取流式响应
                    StringBuilder sb = new StringBuilder();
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
                                                    // 检查是否已经得到完整的计划
                                                    String completeAnswer = answerBuilder.toString();
                                                    if (completeAnswer.contains("【训练计划】") && completeAnswer.contains("【饮食计划】")) {
                                                        return completeAnswer;
                                                    }
                                                }
                                            }
                                        }
                                    }
                                } catch (Exception e) {
                                    // 忽略解析错误
                                }
                                sb.append(data);
                            }
                        }
                    } catch (Exception e) {
                        // 忽略读取错误
                    }
                    // 如果没有找到完整的计划，返回拼接的answer
                    String completeAnswer = answerBuilder.toString();
                    if (!completeAnswer.isEmpty()) {
                        return completeAnswer;
                    }
                    return sb.toString();
                }
            );

            // 解析响应
            if (responseBody != null) {
                // 尝试解析JSON响应
                try {
                    // 尝试解析为OpenAI格式
                    JsonNode rootNode = objectMapper.readTree(responseBody);
                    if (rootNode.has("choices")) {
                        JsonNode choicesNode = rootNode.get("choices");
                        if (choicesNode.isArray() && choicesNode.size() > 0) {
                            JsonNode messageNode = choicesNode.get(0).get("message");
                            if (messageNode != null && messageNode.has("content")) {
                                return messageNode.get("content").asText();
                            }
                        }
                    }
                    // 尝试直接返回响应体
                    return responseBody;
                } catch (Exception e) {
                    System.out.println("解析AI响应失败: " + e.getMessage());
                    // 如果所有解析都失败，返回备用计划
                    return generateFallbackCompletePlan(fitnessGoal);
                }
            }


            return generateFallbackCompletePlan(fitnessGoal);

        } catch (Exception e) {
            System.out.println("AI接口调用失败: " + e.getMessage());
            return generateFallbackCompletePlan(fitnessGoal);
        }
    }

    public String generateCoachResponse(String prompt) {
        try {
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
            headers.set("Authorization", "Bearer " + apiKey);

            // 发送请求
            HttpEntity<Map<String, Object>> entity = new HttpEntity<>(requestBody, headers);
            
            // 使用自定义的响应处理来处理流式响应
            String responseBody = restTemplate.execute(
                apiUrl,
                HttpMethod.POST,
                request -> {
                    request.getHeaders().putAll(entity.getHeaders());
                    try (OutputStream os = request.getBody()) {
                        objectMapper.writeValue(os, entity.getBody());
                    }
                },
                response -> {
                    // 读取流式响应
                    StringBuilder sb = new StringBuilder();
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
                                sb.append(data);
                            }
                        }
                    } catch (Exception e) {
                        // 忽略读取错误
                    }
                    // 返回拼接的answer
                    String completeAnswer = answerBuilder.toString();
                    if (!completeAnswer.isEmpty()) {
                        return completeAnswer;
                    }
                    return sb.toString();
                }
            );

            // 解析响应
            if (responseBody != null) {
                // 尝试解析JSON响应
                try {
                    // 尝试解析为OpenAI格式
                    JsonNode rootNode = objectMapper.readTree(responseBody);
                    if (rootNode.has("choices")) {
                        JsonNode choicesNode = rootNode.get("choices");
                        if (choicesNode.isArray() && choicesNode.size() > 0) {
                            JsonNode messageNode = choicesNode.get(0).get("message");
                            if (messageNode != null && messageNode.has("content")) {
                                return messageNode.get("content").asText();
                            }
                        }
                    }
                    // 尝试直接返回响应体
                    return responseBody;
                } catch (Exception e) {
                    System.out.println("解析AI响应失败: " + e.getMessage());
                    // 如果所有解析都失败，返回备用回复
                    return generateFallbackCoachResponse();
                }
            }

            return generateFallbackCoachResponse();

        } catch (Exception e) {
            System.out.println("AI接口调用失败: " + e.getMessage());
            return generateFallbackCoachResponse();
        }
    }

    private String generateFallbackCoachResponse() {
        String[] responses = {
            "作为你的健身教练，我建议你保持规律的训练计划，结合合理的饮食，这样才能达到最佳效果。",
            "健身是一个长期的过程，坚持是最重要的。建议你制定一个适合自己的训练计划，并严格执行。",
            "合理的休息也是健身的重要组成部分，不要过度训练，给身体足够的恢复时间。",
            "营养摄入对于健身效果至关重要，确保你摄入足够的蛋白质和其他营养素来支持肌肉生长和恢复。",
            "如果你有任何具体的健身问题，随时可以向我咨询，我会为你提供专业的建议。"
        };
        Random random = new Random();
        return responses[random.nextInt(responses.length)];
    }

    private String generateFallbackCompletePlan(String fitnessGoal) {
        StringBuilder content = new StringBuilder();

        content.append("【训练计划】\n");
        content.append("周一：胸部训练\n");
        content.append("  - 俯卧撑：3组 × 12次\n");
        content.append("  - 哑铃卧推：3组 × 10次\n");
        content.append("  - 胸部拉伸：5分钟\n");
        content.append("周二：背部训练\n");
        content.append("  - 引体向上：3组 × 8次\n");
        content.append("  - 哑铃划船：3组 × 10次\n");
        content.append("  - 背部拉伸：5分钟\n");
        content.append("周三：腿部训练\n");
        content.append("  - 深蹲：3组 × 10次\n");
        content.append("  - 腿部屈伸：3组 × 12次\n");
        content.append("  - 腿部拉伸：5分钟\n");
        content.append("周四：肩部训练\n");
        content.append("  - 哑铃推举：3组 × 10次\n");
        content.append("  - 侧平举：3组 × 12次\n");
        content.append("  - 肩部拉伸：5分钟\n");
        content.append("周五：手臂训练\n");
        content.append("  - 二头弯举：3组 × 12次\n");
        content.append("  - 三头下压：3组 × 12次\n");
        content.append("  - 手臂拉伸：5分钟\n");
        content.append("周六：核心训练\n");
        content.append("  - 平板支撑：3组 × 60秒\n");
        content.append("  - 仰卧起坐：3组 × 15次\n");
        content.append("  - 核心拉伸：5分钟\n");
        content.append("周日：休息\n");
        content.append("  - 轻度拉伸：10分钟\n");
        content.append("  - 充足睡眠：8小时\n");
        content.append("\n");
        content.append("【饮食计划】\n");
        content.append("早餐：全麦面包、鸡蛋、牛奶\n");
        content.append("午餐：鸡胸肉、糙米、蔬菜\n");
        content.append("晚餐：鱼肉、红薯、蔬菜\n");
        content.append("加餐：水果、酸奶、坚果\n");

        return content.toString();
    }

    private String buildPrompt(String goalType, String dayName, int dayOfWeek) {
        StringBuilder prompt = new StringBuilder();

        // 目标类型映射
        String goalName = getGoalName(goalType);
        String goalDescription = getGoalDescription(goalType);

        prompt.append("请为一位健身爱好者制定一份详细的训练计划。\n\n");
        prompt.append("【健身目标】").append(goalName).append("\n");
        prompt.append("【目标描述】").append(goalDescription).append("\n");
        prompt.append("【训练日】").append(dayName).append("\n\n");

        prompt.append("请生成一份科学、详细、可执行的训练计划，包含以下内容：\n\n");

        if (dayOfWeek == 7) {
            prompt.append("【休息日安排】\n");
            prompt.append("- 详细的休息和恢复建议\n");
            prompt.append("- 饮食建议\n");
            prompt.append("- 睡眠建议\n");
        } else {
            prompt.append("【热身阶段】（10-15分钟）\n");
            prompt.append("- 具体热身动作\n");
            prompt.append("- 每个动作的时间/次数\n");
            prompt.append("- 要点说明\n\n");

            prompt.append("【主要训练阶段】（40-50分钟）\n");
            prompt.append("- 训练动作名称\n");
            prompt.append("- 组数 × 次数\n");
            prompt.append("- 组间休息时间\n");
            prompt.append("- 动作要点\n");
            prompt.append("- 预计消耗卡路里\n\n");

            prompt.append("【拉伸放松阶段】（10-15分钟）\n");
            prompt.append("- 拉伸动作\n");
            prompt.append("- 每个动作的时间/次数\n\n");

            prompt.append("【今日总结】\n");
            prompt.append("- 总训练时长\n");
            prompt.append("- 总卡路里消耗\n");
            prompt.append("- 饮食建议（根据目标定制）\n");
            prompt.append("- 注意事项\n");
        }

        prompt.append("\n请用清晰的分隔符和格式输出，例如使用'═══════'等符号。");

        return prompt.toString();
    }

    private String getGoalName(String goalType) {
        if ("WEIGHT_LOSS".equals(goalType)) {
            return "减脂";
        } else if ("MUSCLE_GAIN".equals(goalType)) {
            return "增肌";
        } else if ("IMPROVE_FITNESS".equals(goalType)) {
            return "综合健身";
        } else if ("BODY_SHAPING".equals(goalType)) {
            return "塑形";
        } else if ("STRENGTH_IMPROVEMENT".equals(goalType)) {
            return "力量提升";
        } else {
            return "综合健身";
        }
    }

    private String getGoalDescription(String goalType) {
        if ("WEIGHT_LOSS".equals(goalType)) {
            return "通过中高强度有氧+力量训练最大化热量消耗，结合合理饮食实现健康减脂。训练频率：每周5-6天，每周训练总时长约4-5小时。计划特点：燃脂效率高、肌肉流失最小化、逐步提升体能水平。";
        } else if ("MUSCLE_GAIN".equals(goalType)) {
            return "以大重量复合动作为主，分肌群针对性训练。训练频率：每周5天，每天约60-90分钟。计划特点：科学分化训练、充足恢复时间、渐进超负荷原则、最大化肌肉合成。";
        } else if ("IMPROVE_FITNESS".equals(goalType)) {
            return "全面提升心肺功能、力量、耐力和柔韧性。训练频率：每周5-6天，每天约50-70分钟。计划特点：多样化训练内容、均衡发展各项体能、逐步增加训练强度。";
        } else if ("BODY_SHAPING".equals(goalType)) {
            return "轻重量多次数训练结合核心训练，精细雕琢身体线条。训练频率：每周5-6天，每天约50-60分钟。计划特点：针对小肌群训练、注重肌肉线条、结合柔韧性和核心训练。";
        } else if ("STRENGTH_IMPROVEMENT".equals(goalType)) {
            return "以低次数大重量训练为主，强化神经募集能力。训练频率：每周4天，每天约60-75分钟。计划特点：大重量低次数、强调动作质量、充分恢复时间、逐步增加负荷。";
        } else {
            return "根据您的健身目标定制的科学训练计划。全面提升身体素质、科学安排训练内容、注重长期效果。";
        }
    }

    private String parseAIResponse(String responseBody) {
        try {
            JsonNode rootNode = objectMapper.readTree(responseBody);
            JsonNode choicesNode = rootNode.get("choices");

            if (choicesNode != null && choicesNode.isArray() && choicesNode.size() > 0) {
                JsonNode messageNode = choicesNode.get(0).get("message");
                if (messageNode != null) {
                    return messageNode.get("content").asText();
                }
            }

            return generateFallbackPlan("GENERAL", "周一", 1);
        } catch (Exception e) {
            System.out.println("解析AI响应失败: " + e.getMessage());
            return generateFallbackPlan("GENERAL", "周一", 1);
        }
    }

    private String generateFallbackPlan(String goalType, String dayName, int dayOfWeek) {
        StringBuilder content = new StringBuilder();

        content.append("═══════════════════════════════════════\n");
        content.append("【").append(dayName).append("】训练计划\n");
        content.append("═══════════════════════════════════════\n\n");

        if (dayOfWeek == 7) {
            content.append("【今日安排】休息日\n\n");
            content.append("─────────────────────────────────────\n");
            content.append("【休息建议】\n");
            content.append("─────────────────────────────────────\n");
            content.append("1. 保证8-9小时充足睡眠，让肌肉充分恢复\n");
            content.append("2. 可进行轻度拉伸或瑜伽，促进血液循环\n");
            content.append("3. 多补充水分（每天2500-3000ml）\n");
            content.append("4. 饮食均衡，适量摄入蛋白质\n");
            content.append("5. 避免高强度活动，给身体充分休息时间\n\n");
            content.append("【每日营养建议】\n");
            content.append("─────────────────────────────────────\n");
            content.append("- 早餐：鸡蛋、全麦面包、牛奶或豆浆\n");
            content.append("- 午餐：粗粮米饭、鱼肉或鸡胸肉、大量蔬菜\n");
            content.append("- 晚餐：清淡易消化为主，可喝一碗粥或汤\n");
            content.append("- 零食：坚果、水果、酸奶（适量）\n\n");
            content.append("【热量目标】\n");
            content.append("─────────────────────────────────────\n");
            content.append("维持基础代谢（约1800-2000卡路里）\n\n");
        } else {
            String goalName = getGoalName(goalType);

            content.append("【训练目标】").append(goalName).append("\n\n");

            content.append("─────────────────────────────────────\n");
            content.append("【一、热身阶段】（10-15分钟）\n");
            content.append("─────────────────────────────────────\n");
            content.append("1. 慢跑或快走：5分钟\n");
            content.append("   要点：轻度热身，提升心率\n");
            content.append("   预计消耗：30卡路里\n\n");
            content.append("2. 动态拉伸：10分钟\n");
            content.append("   - 手臂绕环：10次\n");
            content.append("   - 腿部摆动：10次/侧\n");
            content.append("   - 髋关节旋转：10次\n");
            content.append("   - 肩部绕环：10次\n");
            content.append("   预计消耗：40卡路里\n\n");

            content.append("─────────────────────────────────────\n");
            content.append("【二、主要训练阶段】（40-50分钟）\n");
            content.append("─────────────────────────────────────\n");

            if ("WEIGHT_LOSS".equals(goalType)) {
                content.append("【今日训练】全身燃脂组合\n\n");
                content.append("1. 深蹲跳 (4组 × 15次)，组间休息：60秒\n");
                content.append("   要点：双脚与肩同宽，膝盖与脚尖方向一致\n");
                content.append("   预计消耗：80卡路里\n\n");
                content.append("2. 俯卧撑 (4组 × 12次)，组间休息：45秒\n");
                content.append("   要点：身体保持一条直线，双手撑地与肩同宽\n");
                content.append("   预计消耗：50卡路里\n\n");
                content.append("3. 哑铃划船 (3组 × 12次/侧)，组间休息：45秒\n");
                content.append("   要点：背部挺直，手肘向后拉，收缩肩胛骨\n");
                content.append("   预计消耗：60卡路里\n\n");
                content.append("4. 平板支撑 (3组 × 45秒)，组间休息：30秒\n");
                content.append("   要点：保持身体一条直线，腹部收紧\n");
                content.append("   预计消耗：40卡路里\n\n");
                content.append("5. 开合跳 (3组 × 30秒)，组间休息：30秒\n");
                content.append("   要点：跳起时手脚打开，落地时并拢\n");
                content.append("   预计消耗：50卡路里\n\n");
            } else if ("MUSCLE_GAIN".equals(goalType)) {
                content.append("【今日训练】力量训练日\n\n");
                content.append("1. 杠铃卧推 (5组 × 8次)，组间休息：90-120秒\n");
                content.append("   重量：最大重量的70-75%\n");
                content.append("   要点：握距略宽于肩，下降时控制速度\n");
                content.append("   预计消耗：100卡路里\n\n");
                content.append("2. 引体向上 (4组 × 8次)，组间休息：90秒\n");
                content.append("   要点：肩胛骨下沉后拉，用背部力量拉起身体\n");
                content.append("   预计消耗：80卡路里\n\n");
                content.append("3. 杠铃深蹲 (5组 × 8次)，组间休息：120秒\n");
                content.append("   重量：最大重量的70-75%\n");
                content.append("   要点：双脚与肩同宽，膝盖与脚尖方向一致\n");
                content.append("   预计消耗：120卡路里\n\n");
                content.append("4. 哑铃推举 (4组 × 10次)，组间休息：60秒\n");
                content.append("   要点：背部挺直，重量适中\n");
                content.append("   预计消耗：70卡路里\n\n");
            } else {
                content.append("【今日训练】综合训练日\n\n");
                content.append("1. 热身组练习：3组 × 12次\n");
                content.append("   预计消耗：50卡路里\n\n");
                content.append("2. 复合动作训练：4组 × 10次\n");
                content.append("   预计消耗：80卡路里\n\n");
                content.append("3. 核心训练：3组 × 15次\n");
                content.append("   预计消耗：50卡路里\n\n");
                content.append("4. 有氧训练：20分钟\n");
                content.append("   预计消耗：150卡路里\n\n");
            }

            content.append("─────────────────────────────────────\n");
            content.append("【三、拉伸放松阶段】（10-15分钟）\n");
            content.append("─────────────────────────────────────\n");
            content.append("1. 全身主要肌群拉伸\n");
            content.append("   - 胸部拉伸：30秒/侧\n");
            content.append("   - 背部拉伸：30秒/侧\n");
            content.append("   - 腿部拉伸：30秒/侧\n");
            content.append("   - 肩部拉伸：30秒/侧\n");
            content.append("   预计消耗：20卡路里\n\n");

            content.append("═══════════════════════════════════════\n");
            content.append("【今日总结】\n");
            content.append("═══════════════════════════════════════\n\n");
            content.append("训练时长：60-75 分钟\n");
            content.append("预计总消耗：320-400 卡路里\n\n");

            content.append("─────────────────────────\n");
            content.append("【每日饮食建议】\n");
            content.append("─────────────────────────\n");

            if ("WEIGHT_LOSS".equals(goalType)) {
                content.append("每日摄入热量 = 基础代谢率 × 0.8（约1500-1800卡路里）\n");
                content.append("建议三大营养素比例：蛋白质30%、碳水化合物40%、脂肪30%\n");
                content.append("饮食要点：早餐必须吃、晚餐少吃主食、多吃蔬菜和蛋白质\n");
            } else if ("MUSCLE_GAIN".equals(goalType)) {
                content.append("每日摄入热量 = 基础代谢率 × 1.2（约2400-2800卡路里）\n");
                content.append("建议三大营养素比例：蛋白质30%、碳水化合物50%、脂肪20%\n");
                content.append("饮食要点：训练前后摄入碳水化合物、每天5-6餐、保证充足蛋白质\n");
            } else {
                content.append("每日摄入热量 = 基础代谢率 × 1.0（约2000-2200卡路里）\n");
                content.append("建议三大营养素比例：蛋白质25%、碳水化合物45%、脂肪30%\n");
                content.append("饮食要点：均衡饮食、多吃蔬果、保持水分充足\n");
            }

            content.append("\n─────────────────────────\n");
            content.append("【注意事项】\n");
            content.append("─────────────────────────\n");
            content.append("1. 保持正确的动作姿势，避免受伤\n");
            content.append("2. 循序渐进增加重量\n");
            content.append("3. 充分休息，避免过度训练\n");
            content.append("4. 训练后及时补充水分和营养\n");
        }

        return content.toString();
    }
}