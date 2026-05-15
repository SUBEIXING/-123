package com.hxx.gym.training.controller;

import com.hxx.gym.common.result.Result;
import com.hxx.gym.training.entity.TrainingPlan;
import com.hxx.gym.training.entity.TrainingPlanDetail;
import com.hxx.gym.training.service.AIService;
import com.hxx.gym.training.service.TrainingPlanDetailService;
import com.hxx.gym.training.service.TrainingPlanService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import com.hxx.gym.common.aop.DistributedLock;
import com.hxx.gym.common.aop.Log;

@RestController
@RequestMapping("/api/training/plan")
public class TrainingPlanController {

    @Autowired
    private TrainingPlanService trainingPlanService;

    @Autowired
    private TrainingPlanDetailService detailService;

    @Autowired
    private AIService aiService;

    @Autowired
    private RestTemplate restTemplate;

    @Log("Add training plan")
    @DistributedLock(key = "'addPlan:' + #plan.userId", waitTime = 5, leaseTime = 30)
    @PostMapping
    public Result<String> addPlan(@RequestBody TrainingPlan plan) {
        trainingPlanService.addPlan(plan);
        return Result.success("添加成功");
    }

    @GetMapping("/user/{userId}")
    public Result<List<TrainingPlan>> getPlansByUser(@PathVariable Long userId) {
        List<TrainingPlan> list = trainingPlanService.getPlansByUser(userId);
        return Result.success(list);
    }

    @GetMapping("/{id}")
    public Result<TrainingPlan> getPlanById(@PathVariable Long id) {
        TrainingPlan plan = trainingPlanService.getPlanById(id);
        return Result.success(plan);
    }

    @GetMapping("/{id}/with-details")
    public Result<Map<String, Object>> getPlanWithDetails(@PathVariable Long id) {
        TrainingPlan plan = trainingPlanService.getPlanById(id);
        List<TrainingPlanDetail> details = detailService.getDetailsByPlanId(id);
        
        // 转换详情数据格式，适配前端字段名
        List<Map<String, Object>> transformedDetails = new ArrayList<>();
        for (TrainingPlanDetail detail : details) {
            Map<String, Object> transformedDetail = new HashMap<>();
            transformedDetail.put("id", detail.getId());
            transformedDetail.put("dayOfWeek", detail.getDayOfWeek());
            transformedDetail.put("exerciseContent", detail.getExerciseContent());
            transformedDetail.put("duration", detail.getDuration());
            transformedDetails.add(transformedDetail);
        }
        
        Map<String, Object> result = new HashMap<>();
        result.put("plan", plan);
        result.put("details", transformedDetails);
        return Result.success(result);
    }

    @GetMapping("/user/{userId}/today")
    public Result<Map<String, Object>> getTodayPlan(@PathVariable Long userId) {
        TrainingPlan plan = trainingPlanService.getCurrentPlan(userId);
        if (plan == null) {
            return Result.success(null);
        }
        
        int currentDay = trainingPlanService.calculateCurrentDay(plan);
        List<TrainingPlanDetail> todayDetails = detailService.getDetailsByPlanIdAndDayNumber(plan.getId(), currentDay);
        
        Map<String, Object> result = new HashMap<>();
        result.put("plan", plan);
        result.put("currentDay", currentDay);
        result.put("todayDetails", todayDetails);
        return Result.success(result);
    }

    @GetMapping("/user/{userId}/current")
    public Result<TrainingPlan> getCurrentPlan(@PathVariable Long userId) {
        TrainingPlan plan = trainingPlanService.getCurrentPlan(userId);
        return Result.success(plan);
    }

    @PutMapping
    public Result<String> updatePlan(@RequestBody TrainingPlan plan) {
        trainingPlanService.updatePlan(plan);
        return Result.success("更新成功");
    }

    @DeleteMapping("/{id}")
    public Result<String> deletePlan(@PathVariable Long id) {
        detailService.deleteDetailsByPlanId(id);
        trainingPlanService.deletePlan(id);
        return Result.success("删除成功");
    }

    @PostMapping("/delete/{id}")
    public Result<String> deletePlanPost(@PathVariable Long id) {
        detailService.deleteDetailsByPlanId(id);
        trainingPlanService.deletePlan(id);
        return Result.success("删除成功");
    }

    @PostMapping("/custom")
    public Result<String> addCustomPlan(@RequestBody Map<String, Object> requestData) {
        try {
            // 提取训练计划信息
            Map<String, Object> planMap = (Map<String, Object>) requestData.get("trainingPlan");
            TrainingPlan plan = new TrainingPlan();
            plan.setPlanName((String) planMap.get("planName"));
            plan.setPlanDescription((String) planMap.get("planDescription"));
            plan.setUserId((Long) planMap.get("userId"));
            plan.setWeekCount((Integer) planMap.get("weekCount"));
            plan.setCreateTime(new Date());
            plan.setUpdateTime(new Date());
            
            // 保存训练计划
            trainingPlanService.addPlan(plan);
            
            // 提取训练计划详情
            List<Map<String, Object>> detailsList = (List<Map<String, Object>>) requestData.get("details");
            for (Map<String, Object> detailMap : detailsList) {
                TrainingPlanDetail detail = new TrainingPlanDetail();
                detail.setPlanId(plan.getId());
                detail.setDayOfWeek((Integer) detailMap.get("dayOfWeek"));
                detail.setDuration((Integer) detailMap.get("duration"));
                
                // 处理训练内容
                List<Map<String, Object>> exercises = (List<Map<String, Object>>) detailMap.get("exercises");
                if (exercises != null && !exercises.isEmpty()) {
                    // 将训练内容转换为字符串
                    StringBuilder exerciseName = new StringBuilder();
                    for (Map<String, Object> exercise : exercises) {
                        exerciseName.append((String) exercise.get("name"));
                        exerciseName.append(" (");
                        exerciseName.append((Integer) exercise.get("sets"));
                        exerciseName.append("组 x ");
                        exerciseName.append((Integer) exercise.get("reps"));
                        exerciseName.append("次)\n");
                    }
                    detail.setExerciseContent(exerciseName.toString());
                }
                
                // 保存训练计划详情
                detailService.addDetail(detail);
            }
            
            return Result.success("创建成功");
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("创建失败: " + e.getMessage());
        }
    }

    @Log("Generate personalized plan")
    @DistributedLock(key = "'generatePlan:' + #userId", waitTime = 10, leaseTime = 60)
    @PostMapping("/generate-personalized/{userId}")
    public Result<String> generatePersonalizedPlan(@PathVariable Long userId) {
        try {
            System.out.println("开始生成个性化训练计划，用户ID: " + userId);
            
            String goalType = "GENERAL";
            String goalDescription = "根据用户情况自动生成的个性化训练计划";
            String dietAdvice = "";
            
            try {
                String goalUrl = "http://gym-user-service:8201/api/user/fitness-goal/user/" + userId + "/latest";
                System.out.println("获取用户健身目标，URL: " + goalUrl);
                ResponseEntity<Result> response = restTemplate.getForEntity(goalUrl, Result.class);
                Result result = response.getBody();
                
                if (result != null && result.getCode() == 200 && result.getData() != null) {
                    Map<String, Object> goalData = (Map<String, Object>) result.getData();
                    goalType = (String) goalData.get("goalType");
                    if (goalType != null) {
                        System.out.println("获取到用户健身目标: " + goalType);
                        switch (goalType) {
                            case "WEIGHT_LOSS":
                                goalDescription = "【减脂计划】12周科学减脂训练方案，通过中高强度有氧+力量训练最大化热量消耗，结合合理饮食实现健康减脂。训练频率：每周5-6天，每周训练总时长约4-5小时。计划特点：燃脂效率高、肌肉流失最小化、逐步提升体能水平。";
                                dietAdvice = "【饮食建议】每日摄入热量 = 基础代谢率 × 0.8（约1500-1800卡路里）。建议三大营养素比例：蛋白质30%（约120-150g）、碳水化合物40%（约150-200g）、脂肪30%（约50-70g）。饮食要点：早餐必须吃、晚餐少吃主食、多吃蔬菜和蛋白质、避免高糖高脂食物、每天饮水2000ml以上。";
                                break;
                            case "MUSCLE_GAIN":
                                goalDescription = "【增肌计划】12周肌肉增长训练方案，以大重量复合动作为主，分肌群针对性训练。训练频率：每周5天，每天约60-90分钟。计划特点：科学分化训练、充足恢复时间、渐进超负荷原则、最大化肌肉合成。";
                                dietAdvice = "【饮食建议】每日摄入热量 = 基础代谢率 × 1.2（约2400-2800卡路里）。建议三大营养素比例：蛋白质30%（约150-180g）、碳水化合物50%（约250-300g）、脂肪20%（约50-60g）。饮食要点：训练前后摄入碳水化合物、每天5-6餐、保证充足蛋白质摄入、充足睡眠7-8小时。";
                                break;
                            case "IMPROVE_FITNESS":
                                goalDescription = "【综合健身计划】12周综合能力提升方案，全面提升心肺功能、力量、耐力和柔韧性。训练频率：每周5-6天，每天约50-70分钟。计划特点：多样化训练内容、均衡发展各项体能、逐步增加训练强度。";
                                dietAdvice = "【饮食建议】每日摄入热量 = 基础代谢率 × 1.0（约2000-2200卡路里）。建议三大营养素比例：蛋白质25%、碳水化合物45%、脂肪30%。饮食要点：均衡饮食、多吃蔬果、适量坚果、保持水分充足、避免过度加工食品。";
                                break;
                            case "BODY_SHAPING":
                                goalDescription = "【塑形计划】12周线条雕刻方案，轻重量多次数训练结合核心训练，精细雕琢身体线条。训练频率：每周5-6天，每天约50-60分钟。计划特点：针对小肌群训练、注重肌肉线条、结合柔韧性和核心训练。";
                                dietAdvice = "【饮食建议】每日摄入热量 = 基础代谢率 × 0.9-1.0（约1800-2000卡路里）。建议三大营养素比例：蛋白质35%、碳水化合物40%、脂肪25%。饮食要点：高蛋白低脂肪、碳水主要在训练前后摄入、多吃蔬菜和水果、适量控制热量。";
                                break;
                            case "STRENGTH_IMPROVEMENT":
                                goalDescription = "【力量提升计划】12周力量增强方案，以低次数大重量训练为主，强化神经募集能力。训练频率：每周4天，每天约60-75分钟。计划特点：大重量低次数、强调动作质量、充分恢复时间、逐步增加负荷。";
                                dietAdvice = "【饮食建议】每日摄入热量 = 基础代谢率 × 1.1-1.2（约2200-2600卡路里）。建议三大营养素比例：蛋白质30%、碳水化合物45%、脂肪25%。饮食要点：高碳水化合物支持训练、充足蛋白质支持肌肉修复、训练后及时补充营养、保证充足睡眠。";
                                break;
                            default:
                                goalDescription = "【综合健身计划】12周个性化训练方案，根据您的健身目标定制的科学训练计划。训练频率：每周5天，每天约60分钟。计划特点：全面提升身体素质、科学安排训练内容、注重长期效果。";
                                dietAdvice = "【饮食建议】保持均衡饮食，每日摄入热量约为基础代谢率的1.0倍（约2000-2200卡路里）。三大营养素比例建议：蛋白质25%、碳水化合物45%、脂肪30%。饮食要点：均衡饮食、多吃蔬果、保持水分充足。";
                        }
                    }
                }
            } catch (Exception e) {
                System.out.println("无法获取健身目标，使用默认值: " + e.getMessage());
            }
            
            TrainingPlan plan = new TrainingPlan();
            String timestamp = new SimpleDateFormat("yyyyMMddHHmmss").format(new Date());
            
            String[] dayNames = {"周一", "周二", "周三", "周四", "周五", "周六", "周日"};
            
            plan.setPlanName("个性化训练计划_" + timestamp);
            plan.setPlanDescription(goalDescription);
            plan.setUserId(userId);
            plan.setWeekCount(12);
            plan.setStatus("ACTIVE");
            plan.setCreateTime(new Date());
            plan.setUpdateTime(new Date());
            
            System.out.println("保存训练计划...");
            trainingPlanService.addPlan(plan);
            System.out.println("训练计划保存成功，计划ID: " + plan.getId());
            
            System.out.println("生成训练计划详情...");
            for (int dayOfWeek = 1; dayOfWeek <= 7; dayOfWeek++) {
                System.out.println("生成第 " + dayOfWeek + " 天的训练计划详情");
                TrainingPlanDetail detail = new TrainingPlanDetail();
                detail.setPlanId(plan.getId());
                detail.setDayOfWeek(dayOfWeek);
                detail.setCreateTime(new Date());

                String dayName = dayNames[dayOfWeek - 1];
                // 使用AI服务生成训练计划内容
                String exerciseContent = aiService.generateTrainingPlan(goalType, dayName, dayOfWeek);

                // 设置训练时长
                if (dayOfWeek == 7) {
                    detail.setDuration(0);
                } else {
                    // 默认训练时长60分钟
                    detail.setDuration(60);
                }

                detail.setExerciseContent(exerciseContent);
                
                System.out.println("保存训练计划详情...");
                try {
                    detailService.addDetail(detail);
                    System.out.println("训练计划详情保存成功");
                } catch (Exception e) {
                    System.out.println("保存训练计划详情失败: " + e.getMessage());
                    e.printStackTrace();
                }
            }
            
            System.out.println("个性化训练计划生成成功");
            return Result.success("生成成功");
        } catch (Exception e) {
            System.out.println("生成个性化训练计划失败: " + e.getMessage());
            e.printStackTrace();
            return Result.error("生成失败: " + e.getMessage());
        }
    }

    @PostMapping("/update/{id}")
    public Result<String> updateCustomPlan(@PathVariable Long id, @RequestBody Map<String, Object> requestData) {
        try {
            // 提取训练计划信息
            Map<String, Object> planMap = (Map<String, Object>) requestData.get("trainingPlan");
            TrainingPlan plan = trainingPlanService.getPlanById(id);
            if (plan == null) {
                return Result.error("训练计划不存在");
            }
            
            // 更新训练计划信息
            plan.setPlanName((String) planMap.get("planName"));
            plan.setPlanDescription((String) planMap.get("planDescription"));
            plan.setWeekCount((Integer) planMap.get("weekCount"));
            plan.setUpdateTime(new Date());
            
            // 保存训练计划
            trainingPlanService.updatePlan(plan);
            
            // 删除原有的训练计划详情
            detailService.deleteDetailsByPlanId(id);
            
            // 提取训练计划详情
            List<Map<String, Object>> detailsList = (List<Map<String, Object>>) requestData.get("details");
            for (Map<String, Object> detailMap : detailsList) {
                TrainingPlanDetail detail = new TrainingPlanDetail();
                detail.setPlanId(plan.getId());
                detail.setDayOfWeek((Integer) detailMap.get("dayOfWeek"));
                detail.setDuration((Integer) detailMap.get("duration"));
                
                // 处理训练内容
                List<Map<String, Object>> exercises = (List<Map<String, Object>>) detailMap.get("exercises");
                if (exercises != null && !exercises.isEmpty()) {
                    // 将训练内容转换为字符串
                    StringBuilder exerciseName = new StringBuilder();
                    for (Map<String, Object> exercise : exercises) {
                        exerciseName.append((String) exercise.get("name"));
                        exerciseName.append(" (");
                        exerciseName.append((Integer) exercise.get("sets"));
                        exerciseName.append("组 x ");
                        exerciseName.append((Integer) exercise.get("reps"));
                        exerciseName.append("次)\n");
                    }
                    detail.setExerciseContent(exerciseName.toString());
                }
                
                // 保存训练计划详情
                detailService.addDetail(detail);
            }
            
            return Result.success("更新成功");
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("更新失败: " + e.getMessage());
        }
    }

    // 搜索训练计划
    @GetMapping("/search")
    public Result<List<TrainingPlan>> searchPlans(@RequestParam Long userId, @RequestParam(required = false) String keyword) {
        try {
            List<TrainingPlan> plans = trainingPlanService.searchPlans(userId, keyword);
            return Result.success(plans);
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("搜索失败: " + e.getMessage());
        }
    }

    // 批量删除训练计划
    @PostMapping("/batch-delete")
    public Result<String> batchDeletePlans(@RequestBody List<Long> planIds) {
        try {
            for (Long planId : planIds) {
                detailService.deleteDetailsByPlanId(planId);
                trainingPlanService.deletePlan(planId);
            }
            return Result.success("批量删除成功");
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("批量删除失败: " + e.getMessage());
        }
    }
    
    // 教练获取其学员的训练计划
    @GetMapping("/trainer/{trainerId}")
    public Result<List<TrainingPlan>> getPlansByTrainer(@PathVariable Long trainerId) {
        List<TrainingPlan> list = trainingPlanService.getPlansByTrainer(trainerId);
        return Result.success(list);
    }
    
    // 教练搜索其学员的训练计划
    @GetMapping("/trainer/{trainerId}/search")
    public Result<List<TrainingPlan>> searchPlansByTrainer(@PathVariable Long trainerId, @RequestParam(required = false) String keyword) {
        try {
            List<TrainingPlan> plans = trainingPlanService.searchPlansByTrainer(trainerId, keyword);
            return Result.success(plans);
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("搜索失败: " + e.getMessage());
        }
    }

    // 导出训练计划
    @GetMapping("/export/{planId}")
    public ResponseEntity<byte[]> exportPlan(@PathVariable Long planId) {
        try {
            TrainingPlan plan = trainingPlanService.getPlanById(planId);
            if (plan == null) {
                return ResponseEntity.badRequest().body("训练计划不存在".getBytes());
            }
            
            List<TrainingPlanDetail> details = detailService.getDetailsByPlanId(planId);
            
            // 生成导出内容
            StringBuilder content = new StringBuilder();
            content.append("训练计划名称: " + plan.getPlanName() + "\n");
            content.append("训练计划描述: " + plan.getPlanDescription() + "\n");
            content.append("训练周期: " + plan.getWeekCount() + "周\n");
            content.append("状态: " + (plan.getStatus().equals("ACTIVE") ? "进行中" : "已暂停") + "\n");
            content.append("创建时间: " + plan.getCreateTime() + "\n");
            content.append("\n======================================\n\n");
            
            for (TrainingPlanDetail detail : details) {
                content.append("第" + detail.getDayOfWeek() + "天\n");
                content.append("训练时长: " + detail.getDuration() + "分钟\n");
                content.append("训练内容:\n" + detail.getExerciseContent() + "\n");
                content.append("--------------------------------------\n\n");
            }
            
            byte[] bytes = content.toString().getBytes("UTF-8");
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.TEXT_PLAIN);
            headers.setContentDisposition(ContentDisposition.builder("attachment").filename(plan.getPlanName() + ".txt").build());
            headers.setContentLength(bytes.length);
            
            return new ResponseEntity<>(bytes, headers, HttpStatus.OK);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.internalServerError().body("导出失败".getBytes());
        }
    }
    


    // 生成个性化训练计划和饮食计划
    @PostMapping("/generate")
    public Result<String> generatePlan(@RequestParam Long userId) {
        try {
            System.out.println("开始生成个性化训练计划和饮食计划，用户ID: " + userId);
            
            // 1. 从用户服务获取当前用户的身体数据
            String bodyDataUrl = "http://gym-user-service:8201/body-data/user/" + userId + "/latest";
            System.out.println("获取用户身体数据，URL: " + bodyDataUrl);
            ResponseEntity<Result> bodyDataResponse = restTemplate.getForEntity(bodyDataUrl, Result.class);
            Result bodyDataResult = bodyDataResponse.getBody();
            
            if (bodyDataResult == null || bodyDataResult.getCode() != 200 || bodyDataResult.getData() == null) {
                return Result.error("无法获取用户身体数据");
            }
            
            Map<String, Object> bodyDataMap = (Map<String, Object>) bodyDataResult.getData();
            Double height = (Double) bodyDataMap.get("height");
            Double weight = (Double) bodyDataMap.get("weight");
            
            // 2. 从用户服务获取当前用户的健身目标
            String goalUrl = "http://gym-user-service:8201/api/user/fitness-goal/user/" + userId + "/latest";
            System.out.println("获取用户健身目标，URL: " + goalUrl);
            ResponseEntity<Result> goalResponse = restTemplate.getForEntity(goalUrl, Result.class);
            Result goalResult = goalResponse.getBody();
            
            String fitnessGoal = "综合健身";
            if (goalResult != null && goalResult.getCode() == 200 && goalResult.getData() != null) {
                Map<String, Object> goalData = (Map<String, Object>) goalResult.getData();
                String goalType = (String) goalData.get("goalType");
                if (goalType != null) {
                    switch (goalType) {
                        case "WEIGHT_LOSS":
                            fitnessGoal = "减脂";
                            break;
                        case "MUSCLE_GAIN":
                            fitnessGoal = "增肌";
                            break;
                        case "IMPROVE_FITNESS":
                            fitnessGoal = "综合健身";
                            break;
                        case "BODY_SHAPING":
                            fitnessGoal = "塑形";
                            break;
                        case "STRENGTH_IMPROVEMENT":
                            fitnessGoal = "力量提升";
                            break;
                    }
                }
            }
            
            // 3. 拼成给智能体的指令
            String prompt = "你是专业健身教练+营养师，请根据用户信息，严格只生成【训练计划】和【饮食计划】，不要任何多余解释、不要闲聊、不要开场白、不要结束语。只输出结果。\n"
                    + "用户信息：\n"
                    + "身高：" + height + "cm\n"
                    + "体重：" + weight + "kg\n"
                    + "目标：" + fitnessGoal + "\n\n"
                    + "请严格按下面格式输出：\n\n"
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
            
            System.out.println("生成的AI指令：" + prompt);
            
            // 4. 调用AI服务生成计划
            String result = aiService.generateCompletePlan(height.toString(), weight.toString(), fitnessGoal);
            
            System.out.println("AI生成的计划：" + result);
            
            // 5. 返回给前端
            return Result.success(result);
        } catch (Exception e) {
            System.out.println("生成计划失败: " + e.getMessage());
            e.printStackTrace();
            return Result.error("生成失败: " + e.getMessage());
        }
    }
    
    // 测试AI服务响应解析
    @PostMapping("/generate/test")
    public Result<String> testGeneratePlan() {
        try {
            System.out.println("开始测试AI服务响应解析");
            
            // 直接调用AI服务，使用测试数据
            String result = aiService.generateCompletePlan("175", "70", "综合健身");
            
            System.out.println("AI生成的计划：" + result);
            
            // 返回给前端
            return Result.success(result);
        } catch (Exception e) {
            System.out.println("测试失败: " + e.getMessage());
            e.printStackTrace();
            return Result.error("测试失败: " + e.getMessage());
        }
    }
}
