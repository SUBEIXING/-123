package com.hxx.gym.controller;

import com.hxx.gym.entity.TrainingPlan;
import com.hxx.gym.entity.TrainingPlanDetail;
import com.hxx.gym.entity.TrainingProgressLog;
import com.hxx.gym.entity.User;
import com.hxx.gym.repository.TrainingProgressLogRepository;
import com.hxx.gym.service.AITrainingPlanService;
import com.hxx.gym.service.TrainingPlanService;
import com.hxx.gym.service.AuthService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@RestController
@RequestMapping({"/api/training-plans", "/api/training/plan", "/api/training/sync"})
public class TrainingPlanController {
    
    @Autowired
    private TrainingPlanService trainingPlanService;
    
    @Autowired
    private AITrainingPlanService aiTrainingPlanService;
    
    @Autowired
    private AuthService authService;
    
    @Autowired
    private TrainingProgressLogRepository progressLogRepository;
    
    // 获取当前登录用户
    private User getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();
        return authService.findByUsername(username);
    }
    
    // 生成训练计划
    @PostMapping("/generate")
    public ResponseEntity<TrainingPlan> generateTrainingPlan(
            @RequestBody TrainingPlanRequest request) {
        // 设置当前用户ID
        User currentUser = getCurrentUser();
        request.getTrainingPlan().setUserId(currentUser.getId());
        return ResponseEntity.ok(trainingPlanService.generateTrainingPlan(
                request.getTrainingPlan(), request.getDetails()));
    }
    
    // 基于用户身体数据和健身目标生成个性化训练计划
    @PostMapping("/generate-personalized")
    public ResponseEntity<?> generatePersonalizedTrainingPlan() {
        try {
            User currentUser = getCurrentUser();
            TrainingPlan plan = trainingPlanService.generatePersonalizedTrainingPlan(currentUser.getId());
            return ResponseEntity.ok(plan);
        } catch (RuntimeException e) {
            // 捕获并返回友好的错误信息
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
    
    // 获取训练计划列表
    @GetMapping
    public ResponseEntity<List<TrainingPlan>> getTrainingPlans() {
        User currentUser = getCurrentUser();
        return ResponseEntity.ok(trainingPlanService.getTrainingPlansByUserId(currentUser.getId()));
    }
    
    // 获取指定用户的训练计划列表（前端使用）
    @GetMapping("/user/{userId}")
    public ResponseEntity<List<TrainingPlan>> getTrainingPlansByUserId(@PathVariable Long userId) {
        return ResponseEntity.ok(trainingPlanService.getTrainingPlansByUserId(userId));
    }
    
    // 获取训练计划详情
    @GetMapping("/{id}")
    public ResponseEntity<TrainingPlanResponse> getTrainingPlanById(@PathVariable Long id) {
        TrainingPlan plan = trainingPlanService.getTrainingPlanById(id);
        List<TrainingPlanDetail> details = trainingPlanService.getTrainingPlanDetails(id);
        return ResponseEntity.ok(new TrainingPlanResponse(plan, details));
    }
    
    // 获取训练计划详情（前端使用）
    @GetMapping("/{id}/with-details")
    public ResponseEntity<TrainingPlanResponse> getTrainingPlanWithDetails(@PathVariable Long id) {
        TrainingPlan plan = trainingPlanService.getTrainingPlanById(id);
        List<TrainingPlanDetail> details = trainingPlanService.getTrainingPlanDetails(id);
        return ResponseEntity.ok(new TrainingPlanResponse(plan, details));
    }
    
    // 更新训练计划
    @PutMapping("/{id}")
    public ResponseEntity<TrainingPlan> updateTrainingPlan(@PathVariable Long id, @RequestBody TrainingPlan trainingPlan) {
        trainingPlan.setId(id);
        // 确保只能更新自己的数据
        User currentUser = getCurrentUser();
        trainingPlan.setUserId(currentUser.getId());
        return ResponseEntity.ok(trainingPlanService.updateTrainingPlan(trainingPlan));
    }
    
    // 更新训练计划（前端使用）
    @PostMapping("/update/{id}")
    public ResponseEntity<?> updateTrainingPlan(@PathVariable Long id, @RequestBody CustomTrainingPlanRequest request) {
        try {
            User currentUser = getCurrentUser();
            request.getTrainingPlan().setId(id);
            request.getTrainingPlan().setUserId(currentUser.getId());
            TrainingPlan plan = trainingPlanService.createCustomTrainingPlan(
                    request.getTrainingPlan(), request.getDetails());
            return ResponseEntity.ok(plan);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
    
    // 创建自定义训练计划
    @PostMapping("/custom")
    public ResponseEntity<?> createCustomTrainingPlan(@RequestBody CustomTrainingPlanRequest request) {
        try {
            User currentUser = getCurrentUser();
            request.getTrainingPlan().setUserId(currentUser.getId());
            TrainingPlan plan = trainingPlanService.createCustomTrainingPlan(
                    request.getTrainingPlan(), request.getDetails());
            return ResponseEntity.ok(plan);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
    
    // 生成个性化训练计划（前端使用）- 使用AI生成
    @PostMapping("/generate-personalized/{userId}")
    public ResponseEntity<?> generatePersonalizedTrainingPlan(@PathVariable Long userId) {
        try {
            // 使用AI生成个性化训练计划
            TrainingPlan plan = aiTrainingPlanService.generateAIPlan(userId);
            return ResponseEntity.ok(plan);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
    
    // 删除训练计划
    @PostMapping("/delete/{id}")
    public ResponseEntity<?> deleteTrainingPlan(@PathVariable Long id) {
        try {
            trainingPlanService.deleteTrainingPlan(id);
            return ResponseEntity.ok().build();
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
    
    // 批量删除训练计划
    @PostMapping("/batch-delete")
    public ResponseEntity<?> batchDeleteTrainingPlans(@RequestBody List<Long> planIds) {
        try {
            for (Long id : planIds) {
                trainingPlanService.deleteTrainingPlan(id);
            }
            return ResponseEntity.ok().build();
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
    
    // 搜索训练计划
    @GetMapping("/search")
    public ResponseEntity<List<TrainingPlan>> searchTrainingPlans(@RequestParam Long userId, @RequestParam String keyword) {
        List<TrainingPlan> plans = trainingPlanService.getTrainingPlansByUserId(userId);
        // 简单的关键字搜索
        if (keyword != null && !keyword.isEmpty()) {
            plans = plans.stream()
                    .filter(plan -> plan.getPlanName().toLowerCase().contains(keyword.toLowerCase()) ||
                            (plan.getPlanDescription() != null && plan.getPlanDescription().toLowerCase().contains(keyword.toLowerCase())))
                    .collect(java.util.stream.Collectors.toList());
        }
        return ResponseEntity.ok(plans);
    }
    
    // 导出训练计划
    @GetMapping("/export/{id}")
    public ResponseEntity<String> exportTrainingPlan(@PathVariable Long id) {
        try {
            TrainingPlan plan = trainingPlanService.getTrainingPlanById(id);
            List<TrainingPlanDetail> details = trainingPlanService.getTrainingPlanDetails(id);
            
            // 生成导出内容
            StringBuilder sb = new StringBuilder();
            sb.append("训练计划: " + plan.getPlanName() + "\n");
            sb.append("描述: " + (plan.getPlanDescription() != null ? plan.getPlanDescription() : "无") + "\n");
            sb.append("周数: " + plan.getWeekCount() + " 周\n");
            sb.append("\n每周训练安排:\n");
            
            for (TrainingPlanDetail detail : details) {
                sb.append("第 " + detail.getDayOfWeek() + " 天:\n");
                sb.append(detail.getExerciseContent() + "\n");
                sb.append("预计时长: " + detail.getDuration() + " 分钟\n\n");
            }
            
            return ResponseEntity.ok(sb.toString());
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
    
    // 内部请求类
    public static class CustomTrainingPlanRequest {
        private TrainingPlan trainingPlan;
        private List<CustomPlanDetail> details;
        
        public TrainingPlan getTrainingPlan() {
            return trainingPlan;
        }
        public void setTrainingPlan(TrainingPlan trainingPlan) {
            this.trainingPlan = trainingPlan;
        }
        public List<CustomPlanDetail> getDetails() {
            return details;
        }
        public void setDetails(List<CustomPlanDetail> details) {
            this.details = details;
        }
    }
    
    public static class CustomPlanDetail {
        private Integer dayOfWeek;
        private String exerciseContent;
        private Integer duration;
        private List<ExerciseItem> exercises;
        
        public Integer getDayOfWeek() {
            return dayOfWeek;
        }
        public void setDayOfWeek(Integer dayOfWeek) {
            this.dayOfWeek = dayOfWeek;
        }
        public String getExerciseContent() {
            return exerciseContent;
        }
        public void setExerciseContent(String exerciseContent) {
            this.exerciseContent = exerciseContent;
        }
        public Integer getDuration() {
            return duration;
        }
        public void setDuration(Integer duration) {
            this.duration = duration;
        }
        public List<ExerciseItem> getExercises() {
            return exercises;
        }
        public void setExercises(List<ExerciseItem> exercises) {
            this.exercises = exercises;
        }
    }
    
    public static class ExerciseItem {
        private String name;
        private Integer sets;
        private Integer reps;
        private Integer weight;
        private Integer restTime;
        
        public String getName() {
            return name;
        }
        public void setName(String name) {
            this.name = name;
        }
        public Integer getSets() {
            return sets;
        }
        public void setSets(Integer sets) {
            this.sets = sets;
        }
        public Integer getReps() {
            return reps;
        }
        public void setReps(Integer reps) {
            this.reps = reps;
        }
        public Integer getWeight() {
            return weight;
        }
        public void setWeight(Integer weight) {
            this.weight = weight;
        }
        public Integer getRestTime() {
            return restTime;
        }
        public void setRestTime(Integer restTime) {
            this.restTime = restTime;
        }
    }
    
    // 内部请求类
    static class TrainingPlanRequest {
        private TrainingPlan trainingPlan;
        private List<TrainingPlanDetail> details;
        
        // getters and setters
        public TrainingPlan getTrainingPlan() {
            return trainingPlan;
        }
        public void setTrainingPlan(TrainingPlan trainingPlan) {
            this.trainingPlan = trainingPlan;
        }
        public List<TrainingPlanDetail> getDetails() {
            return details;
        }
        public void setDetails(List<TrainingPlanDetail> details) {
            this.details = details;
        }
    }
    
    // 内部响应类
    static class TrainingPlanResponse {
        private TrainingPlan plan;
        private List<TrainingPlanDetail> details;
        
        public TrainingPlanResponse(TrainingPlan trainingPlan, List<TrainingPlanDetail> details) {
            this.plan = trainingPlan;
            this.details = details;
        }
        
        // getters and setters
        public TrainingPlan getPlan() {
            return plan;
        }
        public void setPlan(TrainingPlan plan) {
            this.plan = plan;
        }
        public List<TrainingPlanDetail> getDetails() {
            return details;
        }
        public void setDetails(List<TrainingPlanDetail> details) {
            this.details = details;
        }
    }
    
    // 同步训练进度
    @PostMapping("/progress")
    public ResponseEntity<?> syncTrainingProgress(@RequestBody TrainingProgressRequest request) {
        try {
            User currentUser = getCurrentUser();
            log.info("用户{}同步训练进度，计划ID: {}", currentUser.getId(), request.getPlanId());
            
            // 创建训练进度日志
            TrainingProgressLog logEntry = new TrainingProgressLog();
            logEntry.setUserId(currentUser.getId());
            logEntry.setPlanId(request.getPlanId());
            logEntry.setElapsedSeconds(request.getElapsedSeconds());
            logEntry.setCompletedCount(request.getCompletedCount());
            logEntry.setTotalCount(request.getTotalCount());
            logEntry.setCaloriesBurned(request.getCalories());
            logEntry.setClientTimestamp(request.getTimestamp());
            
            // 保存到数据库
            TrainingProgressLog savedLog = progressLogRepository.save(logEntry);
            log.info("训练进度同步成功，日志ID: {}", savedLog.getId());
            
            // 返回成功响应
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("logId", savedLog.getId());
            response.put("progressPercent", savedLog.getProgressPercent());
            response.put("message", "训练进度同步成功");
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            log.error("同步训练进度失败: {}", e.getMessage(), e);
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }
    
    // 同步动作更新
    @PostMapping("/exercise")
    public ResponseEntity<?> syncExerciseUpdate(@RequestBody ExerciseUpdateRequest request) {
        try {
            User currentUser = getCurrentUser();
            log.info("用户{}同步动作更新，计划ID: {}, 动作ID: {}, 动作: {}", 
                    currentUser.getId(), request.getPlanId(), request.getExerciseId(), request.getAction());
            
            // 创建动作更新日志
            TrainingProgressLog logEntry = new TrainingProgressLog();
            logEntry.setUserId(currentUser.getId());
            logEntry.setPlanId(request.getPlanId());
            logEntry.setElapsedSeconds(request.getElapsedSeconds());
            logEntry.setClientTimestamp(request.getTimestamp());
            
            // 根据动作类型设置不同的值
            if ("START".equals(request.getAction())) {
                logEntry.setCompletedCount(0);
                logEntry.setTotalCount(1);
            } else if ("COMPLETE".equals(request.getAction())) {
                logEntry.setCompletedCount(1);
                logEntry.setTotalCount(1);
            }
            
            // 保存到数据库
            TrainingProgressLog savedLog = progressLogRepository.save(logEntry);
            log.info("动作更新同步成功，日志ID: {}", savedLog.getId());
            
            // 返回成功响应
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("logId", savedLog.getId());
            response.put("message", "动作更新同步成功");
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            log.error("同步动作更新失败: {}", e.getMessage(), e);
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }
    
    // 训练进度请求类
    static class TrainingProgressRequest {
        private Long planId;
        private Integer elapsedSeconds;
        private Integer completedCount;
        private Integer totalCount;
        private Integer calories;
        private String timestamp;
        
        // getters and setters
        public Long getPlanId() {
            return planId;
        }
        public void setPlanId(Long planId) {
            this.planId = planId;
        }
        public Integer getElapsedSeconds() {
            return elapsedSeconds;
        }
        public void setElapsedSeconds(Integer elapsedSeconds) {
            this.elapsedSeconds = elapsedSeconds;
        }
        public Integer getCompletedCount() {
            return completedCount;
        }
        public void setCompletedCount(Integer completedCount) {
            this.completedCount = completedCount;
        }
        public Integer getTotalCount() {
            return totalCount;
        }
        public void setTotalCount(Integer totalCount) {
            this.totalCount = totalCount;
        }
        public Integer getCalories() {
            return calories;
        }
        public void setCalories(Integer calories) {
            this.calories = calories;
        }
        public String getTimestamp() {
            return timestamp;
        }
        public void setTimestamp(String timestamp) {
            this.timestamp = timestamp;
        }
        
        @Override
        public String toString() {
            return "TrainingProgressRequest{" +
                    "planId=" + planId +
                    ", elapsedSeconds=" + elapsedSeconds +
                    ", completedCount=" + completedCount +
                    ", totalCount=" + totalCount +
                    ", calories=" + calories +
                    ", timestamp='" + timestamp + '\'' +
                    '}';
        }
    }
    
    // 动作更新请求类
    static class ExerciseUpdateRequest {
        private Long planId;
        private Object exerciseId;
        private String action;
        private String timestamp;
        private Integer elapsedSeconds;
        
        // getters and setters
        public Long getPlanId() {
            return planId;
        }
        public void setPlanId(Long planId) {
            this.planId = planId;
        }
        public Object getExerciseId() {
            return exerciseId;
        }
        public void setExerciseId(Object exerciseId) {
            this.exerciseId = exerciseId;
        }
        public String getAction() {
            return action;
        }
        public void setAction(String action) {
            this.action = action;
        }
        public String getTimestamp() {
            return timestamp;
        }
        public void setTimestamp(String timestamp) {
            this.timestamp = timestamp;
        }
        public Integer getElapsedSeconds() {
            return elapsedSeconds;
        }
        public void setElapsedSeconds(Integer elapsedSeconds) {
            this.elapsedSeconds = elapsedSeconds;
        }
        
        @Override
        public String toString() {
            return "ExerciseUpdateRequest{" +
                    "planId=" + planId +
                    ", exerciseId=" + exerciseId +
                    ", action='" + action + '\'' +
                    ", timestamp='" + timestamp + '\'' +
                    ", elapsedSeconds=" + elapsedSeconds +
                    '}';
        }
    }
}