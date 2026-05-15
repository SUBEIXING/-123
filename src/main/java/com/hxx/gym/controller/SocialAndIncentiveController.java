package com.hxx.gym.controller;

import com.hxx.gym.entity.Achievement;
import com.hxx.gym.entity.UserAchievement;
import com.hxx.gym.service.SocialAndIncentiveService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/social")
public class SocialAndIncentiveController {
    
    @Autowired
    private SocialAndIncentiveService socialAndIncentiveService;
    
    // 初始化成就数据
    @PostMapping("/achievements/init")
    public ResponseEntity<?> initAchievements() {
        socialAndIncentiveService.initAchievements();
        return ResponseEntity.ok().build();
    }
    
    // 检查并解锁成就
    @PostMapping("/achievements/check/{userId}")
    public ResponseEntity<?> checkAndUnlockAchievements(
            @PathVariable Long userId) {
        socialAndIncentiveService.checkAndUnlockAchievements(userId);
        return ResponseEntity.ok().build();
    }
    
    // 获取用户已解锁的成就
    @GetMapping("/achievements/user/{userId}")
    public ResponseEntity<List<UserAchievement>> getUserAchievements(
            @PathVariable Long userId) {
        List<UserAchievement> achievements = socialAndIncentiveService.getUserAchievements(userId);
        return ResponseEntity.ok(achievements);
    }
    
    // 获取所有成就
    @GetMapping("/achievements")
    public ResponseEntity<List<Achievement>> getAllAchievements() {
        List<Achievement> achievements = socialAndIncentiveService.getAllAchievements();
        return ResponseEntity.ok(achievements);
    }
    
    // 获取用户未解锁的成就
    @GetMapping("/achievements/unlocked/{userId}")
    public ResponseEntity<List<Achievement>> getUnlockedAchievements(
            @PathVariable Long userId) {
        List<Achievement> achievements = socialAndIncentiveService.getUnlockedAchievements(userId);
        return ResponseEntity.ok(achievements);
    }
    
    // 分享训练记录
    @PostMapping("/share/record/{recordId}")
    public ResponseEntity<String> shareTrainingRecord(
            @PathVariable Long recordId) {
        String shareLink = socialAndIncentiveService.shareTrainingRecord(recordId);
        return ResponseEntity.ok(shareLink);
    }
    
    // 分享训练计划
    @PostMapping("/share/plan/{planId}")
    public ResponseEntity<String> shareTrainingPlan(
            @PathVariable Long planId) {
        String shareLink = socialAndIncentiveService.shareTrainingPlan(planId);
        return ResponseEntity.ok(shareLink);
    }
}