package com.hxx.gym.controller;

import com.hxx.gym.entity.User;
import com.hxx.gym.service.AuthService;
import com.hxx.gym.service.StatisticsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/statistics")
public class StatisticsController {

    @Autowired
    private StatisticsService statisticsService;

    @Autowired
    private AuthService authService;

    // 获取当前登录用户
    private User getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();
        return authService.findByUsername(username);
    }

    // 获取用户基本统计数据
    @GetMapping("/basic")
    public ResponseEntity<Map<String, Object>> getBasicStats() {
        User currentUser = getCurrentUser();
        return ResponseEntity.ok(statisticsService.getUserBasicStats(currentUser.getId()));
    }

    // 获取最近训练记录
    @GetMapping("/recent-trainings")
    public ResponseEntity<List<Map<String, Object>>> getRecentTrainings(@RequestParam(defaultValue = "7") int days) {
        User currentUser = getCurrentUser();
        return ResponseEntity.ok(statisticsService.getRecentTrainings(currentUser.getId(), days));
    }

    // 获取身体数据趋势
    @GetMapping("/body-data-trend")
    public ResponseEntity<List<Map<String, Object>>> getBodyDataTrend(@RequestParam(defaultValue = "30") int days) {
        User currentUser = getCurrentUser();
        return ResponseEntity.ok(statisticsService.getBodyDataTrend(currentUser.getId(), days));
    }

    // 获取训练类型分布
    @GetMapping("/exercise-type-distribution")
    public ResponseEntity<List<Map<String, Object>>> getExerciseTypeDistribution() {
        User currentUser = getCurrentUser();
        return ResponseEntity.ok(statisticsService.getExerciseTypeDistribution(currentUser.getId()));
    }

    // 获取肌肉群训练分布
    @GetMapping("/muscle-group-distribution")
    public ResponseEntity<List<Map<String, Object>>> getMuscleGroupDistribution() {
        User currentUser = getCurrentUser();
        return ResponseEntity.ok(statisticsService.getMuscleGroupDistribution(currentUser.getId()));
    }

    // 获取健身目标完成进度
    @GetMapping("/fitness-goal-progress")
    public ResponseEntity<Map<String, Object>> getFitnessGoalProgress() {
        User currentUser = getCurrentUser();
        return ResponseEntity.ok(statisticsService.getFitnessGoalProgress(currentUser.getId()));
    }
}
