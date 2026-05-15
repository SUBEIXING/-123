package com.hxx.gym.controller;

import com.hxx.gym.entity.TrainingProgress;
import com.hxx.gym.service.TrainingProgressService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/training/progress")
public class TrainingProgressController {
    
    @Autowired
    private TrainingProgressService trainingProgressService;
    
    // 获取用户的训练进度
    @GetMapping("/user/{userId}/plan/{planId}")
    public ResponseEntity<TrainingProgress> getTrainingProgress(
            @PathVariable Long userId, @PathVariable Long planId) {
        TrainingProgress progress = trainingProgressService.getTrainingProgress(userId, planId);
        return ResponseEntity.ok(progress);
    }
    
    // 获取用户的所有训练进度
    @GetMapping("/user/{userId}")
    public ResponseEntity<List<TrainingProgress>> getTrainingProgressByUserId(
            @PathVariable Long userId) {
        List<TrainingProgress> progressList = trainingProgressService.getTrainingProgressByUserId(userId);
        return ResponseEntity.ok(progressList);
    }
    
    // 计算并更新训练进度
    @PostMapping("/calculate/{userId}/{planId}")
    public ResponseEntity<TrainingProgress> calculateTrainingProgress(
            @PathVariable Long userId, @PathVariable Long planId) {
        TrainingProgress progress = trainingProgressService.calculateAndUpdateProgress(userId, planId);
        return ResponseEntity.ok(progress);
    }
    
    // 更新训练进度
    @PutMapping("/{id}")
    public ResponseEntity<TrainingProgress> updateTrainingProgress(
            @PathVariable Long id, @RequestBody TrainingProgress progress) {
        progress.setId(id);
        TrainingProgress updatedProgress = trainingProgressService.updateTrainingProgress(progress);
        return ResponseEntity.ok(updatedProgress);
    }
}