package com.hxx.gym.training.controller;

import com.hxx.gym.common.result.Result;
import com.hxx.gym.training.entity.TrainingFeedback;
import com.hxx.gym.training.service.TrainingFeedbackService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/feedback")
public class TrainingFeedbackController {

    @Autowired
    private TrainingFeedbackService trainingFeedbackService;

    @PostMapping
    public Result<String> addFeedback(@RequestBody TrainingFeedback feedback) {
        trainingFeedbackService.addFeedback(feedback);
        return Result.success("添加成功");
    }

    @GetMapping("/user/{userId}")
    public Result<List<TrainingFeedback>> getFeedbacksByUser(@PathVariable Long userId) {
        List<TrainingFeedback> list = trainingFeedbackService.getFeedbacksByUser(userId);
        return Result.success(list);
    }

    @GetMapping("/plan/{planId}")
    public Result<List<TrainingFeedback>> getFeedbacksByPlan(@PathVariable Long planId) {
        List<TrainingFeedback> list = trainingFeedbackService.getFeedbacksByPlan(planId);
        return Result.success(list);
    }

    @GetMapping("/{id}")
    public Result<TrainingFeedback> getFeedbackById(@PathVariable Long id) {
        TrainingFeedback feedback = trainingFeedbackService.getFeedbackById(id);
        return Result.success(feedback);
    }

    @PutMapping
    public Result<String> updateFeedback(@RequestBody TrainingFeedback feedback) {
        trainingFeedbackService.updateFeedback(feedback);
        return Result.success("更新成功");
    }

    @DeleteMapping("/{id}")
    public Result<String> deleteFeedback(@PathVariable Long id) {
        trainingFeedbackService.deleteFeedback(id);
        return Result.success("删除成功");
    }
}