package com.hxx.gym.controller;

import com.hxx.gym.entity.Achievement;
import com.hxx.gym.entity.UserAchievement;
import com.hxx.gym.service.AchievementService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/achievement")
public class AchievementController {

    @Autowired
    private AchievementService achievementService;

    // 管理员发布成就
    @PostMapping
    public ResponseEntity<Achievement> createAchievement(@RequestBody Achievement achievement) {
        Achievement createdAchievement = achievementService.createAchievement(achievement);
        return ResponseEntity.ok(createdAchievement);
    }

    // 管理员更新成就
    @PutMapping("/{id}")
    public ResponseEntity<Achievement> updateAchievement(@PathVariable Long id, @RequestBody Achievement achievement) {
        achievement.setId(id);
        Achievement updatedAchievement = achievementService.updateAchievement(achievement);
        return ResponseEntity.ok(updatedAchievement);
    }

    // 管理员删除成就
    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteAchievement(@PathVariable Long id) {
        achievementService.deleteAchievement(id);
        return ResponseEntity.ok("成就删除成功");
    }

    // 管理员获取所有成就
    @GetMapping
    public ResponseEntity<List<Achievement>> getAllAchievements() {
        List<Achievement> achievements = achievementService.getAllAchievements();
        return ResponseEntity.ok(achievements);
    }

    // 根据类型获取成就
    @GetMapping("/type/{type}")
    public ResponseEntity<List<Achievement>> getAchievementsByType(@PathVariable String type) {
        List<Achievement> achievements = achievementService.getAchievementsByType(type);
        return ResponseEntity.ok(achievements);
    }

    // 根据ID获取成就
    @GetMapping("/{id}")
    public ResponseEntity<Achievement> getAchievementById(@PathVariable Long id) {
        Achievement achievement = achievementService.getAchievementById(id);
        return ResponseEntity.ok(achievement);
    }

    // 用户获取已解锁的成就
    @GetMapping("/user/{userId}")
    public ResponseEntity<List<UserAchievement>> getUserAchievements(@PathVariable Long userId) {
        List<UserAchievement> userAchievements = achievementService.getUserAchievements(userId);
        return ResponseEntity.ok(userAchievements);
    }

    // 用户解锁成就
    @PostMapping("/unlock/{userId}/{achievementId}")
    public ResponseEntity<UserAchievement> unlockAchievement(@PathVariable Long userId, @PathVariable Long achievementId) {
        UserAchievement userAchievement = achievementService.unlockAchievement(userId, achievementId);
        return ResponseEntity.ok(userAchievement);
    }

    // 检查用户是否已解锁某成就
    @GetMapping("/check/{userId}/{achievementId}")
    public ResponseEntity<Boolean> checkAchievement(@PathVariable Long userId, @PathVariable Long achievementId) {
        boolean hasUnlocked = achievementService.hasUnlockedAchievement(userId, achievementId);
        return ResponseEntity.ok(hasUnlocked);
    }

    // 批量检查并解锁用户成就
    @PostMapping("/check-and-unlock/{userId}")
    public ResponseEntity<String> checkAndUnlockAchievements(@PathVariable Long userId, @RequestParam String type, @RequestParam int value) {
        achievementService.checkAndUnlockAchievements(userId, type, value);
        return ResponseEntity.ok("成就检查和解锁完成");
    }
}