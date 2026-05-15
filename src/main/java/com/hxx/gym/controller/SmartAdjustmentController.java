package com.hxx.gym.controller;

import com.hxx.gym.entity.TrainingFeedback;
import com.hxx.gym.service.SmartAdjustmentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/training/feedback")
public class SmartAdjustmentController {
    
    @Autowired
    private SmartAdjustmentService smartAdjustmentService;
    
    // 提交训练反馈
    @PostMapping
    public ResponseEntity<TrainingFeedback> submitFeedback(
            @RequestBody TrainingFeedback feedback) {
        TrainingFeedback savedFeedback = smartAdjustmentService.submitFeedback(feedback);
        return ResponseEntity.ok(savedFeedback);
    }
    
    // 获取用户的训练反馈
    @GetMapping("/user/{userId}")
    public ResponseEntity<List<TrainingFeedback>> getTrainingFeedbackByUserId(
            @PathVariable Long userId) {
        List<TrainingFeedback> feedbackList = smartAdjustmentService.getTrainingFeedbackByUserId(userId);
        return ResponseEntity.ok(feedbackList);
    }
    
    // 获取计划的训练反馈
    @GetMapping("/plan/{planId}")
    public ResponseEntity<List<TrainingFeedback>> getTrainingFeedbackByPlanId(
            @PathVariable Long planId) {
        List<TrainingFeedback> feedbackList = smartAdjustmentService.getTrainingFeedbackByPlanId(planId);
        return ResponseEntity.ok(feedbackList);
    }
    
    // 根据记录ID获取反馈
    @GetMapping("/record/{recordId}")
    public ResponseEntity<TrainingFeedback> getTrainingFeedbackByRecordId(
            @PathVariable Long recordId) {
        TrainingFeedback feedback = smartAdjustmentService.getTrainingFeedbackByRecordId(recordId);
        return ResponseEntity.ok(feedback);
    }
    
    // 获取用户对特定计划的反馈
    @GetMapping("/user/{userId}/plan/{planId}")
    public ResponseEntity<List<TrainingFeedback>> getTrainingFeedbackByUserIdAndPlanId(
            @PathVariable Long userId, @PathVariable Long planId) {
        List<TrainingFeedback> feedbackList = smartAdjustmentService.getTrainingFeedbackByUserIdAndPlanId(userId, planId);
        return ResponseEntity.ok(feedbackList);
    }
    
    // 更新训练反馈
    @PutMapping("/{id}")
    public ResponseEntity<TrainingFeedback> updateTrainingFeedback(
            @PathVariable Long id, @RequestBody TrainingFeedback feedback) {
        feedback.setId(id);
        TrainingFeedback updatedFeedback = smartAdjustmentService.updateTrainingFeedback(feedback);
        return ResponseEntity.ok(updatedFeedback);
    }
    
    // 删除训练反馈
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteTrainingFeedback(
            @PathVariable Long id) {
        smartAdjustmentService.deleteTrainingFeedback(id);
        return ResponseEntity.ok().build();
    }
}