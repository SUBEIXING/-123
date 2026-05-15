package com.hxx.gym.controller;

import com.hxx.gym.entity.TrainingRecord;
import com.hxx.gym.entity.TrainingRecordDetail;
import com.hxx.gym.entity.User;
import com.hxx.gym.service.TrainingRecordService;
import com.hxx.gym.service.AuthService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/training/record")
public class TrainingRecordController {
    
    @Autowired
    private TrainingRecordService trainingRecordService;
    
    @Autowired
    private AuthService authService;
    
    // 获取当前登录用户
    private User getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();
        return authService.findByUsername(username);
    }
    
    // 录入训练记录
    @PostMapping
    public ResponseEntity<TrainingRecord> createTrainingRecord(@RequestBody TrainingRecord record) {
        // 设置当前用户ID
        User currentUser = getCurrentUser();
        record.setUserId(currentUser.getId());
        return ResponseEntity.ok(trainingRecordService.createTrainingRecord(record));
    }
    
    // 获取训练记录列表
    @GetMapping
    public ResponseEntity<List<TrainingRecord>> getTrainingRecords() {
        User currentUser = getCurrentUser();
        return ResponseEntity.ok(trainingRecordService.getTrainingRecordsByUserId(currentUser.getId()));
    }
    
    // 根据用户ID获取训练记录
    @GetMapping("/user/{userId}")
    public ResponseEntity<List<TrainingRecord>> getTrainingRecordsByUserId(@PathVariable Long userId) {
        return ResponseEntity.ok(trainingRecordService.getTrainingRecordsByUserId(userId));
    }
    
    // 获取训练统计
    @GetMapping("/stats")
    public ResponseEntity<TrainingStatsResponse> getTrainingStats() {
        User currentUser = getCurrentUser();
        List<TrainingRecord> records = trainingRecordService.getTrainingRecordsByUserId(currentUser.getId());
        // 简单统计实现
        TrainingStatsResponse stats = new TrainingStatsResponse();
        stats.setTotalTrainingDays(records.size());
        stats.setTotalDuration(records.stream().mapToInt(TrainingRecord::getDuration).sum());
        stats.setTrainingProgress(trainingRecordService.getTrainingProgress(currentUser.getId()));
        return ResponseEntity.ok(stats);
    }
    
    // 获取训练进度
    @GetMapping("/progress")
    public ResponseEntity<Integer> getTrainingProgress() {
        User currentUser = getCurrentUser();
        return ResponseEntity.ok(trainingRecordService.getTrainingProgress(currentUser.getId()));
    }
    
    // 内部响应类
static class TrainingStatsResponse {
    private int totalTrainingDays;
    private int totalDuration;
    private int trainingProgress;
    
    // getters and setters
    public int getTotalTrainingDays() {
        return totalTrainingDays;
    }
    public void setTotalTrainingDays(int totalTrainingDays) {
        this.totalTrainingDays = totalTrainingDays;
    }
    public int getTotalDuration() {
        return totalDuration;
    }
    public void setTotalDuration(int totalDuration) {
        this.totalDuration = totalDuration;
    }
    public int getTrainingProgress() {
        return trainingProgress;
    }
    public void setTrainingProgress(int trainingProgress) {
        this.trainingProgress = trainingProgress;
    }
}

// 批量保存训练记录详情
@PostMapping("/details/batch")
public ResponseEntity<List<TrainingRecordDetail>> saveTrainingRecordDetails(@RequestBody List<TrainingRecordDetail> details) {
    List<TrainingRecordDetail> savedDetails = trainingRecordService.saveTrainingRecordDetails(details);
    return ResponseEntity.ok(savedDetails);
}

// 根据训练记录ID获取详情列表
@GetMapping("/details/{recordId}")
public ResponseEntity<List<TrainingRecordDetail>> getTrainingRecordDetails(@PathVariable Long recordId) {
    List<TrainingRecordDetail> details = trainingRecordService.getTrainingRecordDetails(recordId);
    return ResponseEntity.ok(details);
}

// 保存单个训练记录详情
@PostMapping("/details")
public ResponseEntity<TrainingRecordDetail> saveTrainingRecordDetail(@RequestBody TrainingRecordDetail detail) {
    TrainingRecordDetail savedDetail = trainingRecordService.saveTrainingRecordDetail(detail);
    return ResponseEntity.ok(savedDetail);
}

// 根据计划ID获取训练记录
@GetMapping("/plan/{planId}")
public ResponseEntity<List<TrainingRecord>> getTrainingRecordsByPlanId(@PathVariable Long planId) {
    List<TrainingRecord> records = trainingRecordService.getTrainingRecordsByPlanId(planId);
    return ResponseEntity.ok(records);
}

// 打卡训练记录
@PostMapping("/check-in")
public ResponseEntity<TrainingRecord> checkInTrainingRecord(@RequestBody Map<String, Object> request) {
    Long recordId = Long.valueOf(request.get("recordId").toString());
    String notes = (String) request.get("notes");
    
    TrainingRecord record = trainingRecordService.getTrainingRecordById(recordId);
    if (record != null) {
        record.setNotes(notes);
        TrainingRecord updatedRecord = trainingRecordService.updateTrainingRecord(record);
        return ResponseEntity.ok(updatedRecord);
    }
    return ResponseEntity.notFound().build();
}
}
