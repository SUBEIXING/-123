package com.hxx.gym.training.controller;

import com.hxx.gym.common.result.Result;
import com.hxx.gym.training.service.TrainingProgressService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/progress")
public class TrainingProgressController {

    @Autowired
    private TrainingProgressService trainingProgressService;

    @GetMapping("/user/{userId}")
    public Result<Object> getTrainingProgress(@PathVariable Long userId) {
        try {
            Object progress = trainingProgressService.calculateProgress(userId);
            return Result.success(progress);
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("获取训练进度失败: " + e.getMessage());
        }
    }
}
