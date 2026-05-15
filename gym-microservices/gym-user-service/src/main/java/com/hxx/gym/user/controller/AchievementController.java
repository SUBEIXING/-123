package com.hxx.gym.user.controller;

import com.hxx.gym.common.result.Result;
import com.hxx.gym.user.entity.Achievement;
import com.hxx.gym.user.entity.UserAchievement;
import com.hxx.gym.user.service.AchievementService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/achievement")
public class AchievementController {

    @Autowired
    private AchievementService achievementService;

    // 获取所有成就
    @GetMapping
    public Result<List<Achievement>> getAllAchievements() {
        List<Achievement> achievements = achievementService.getAllAchievements();
        return Result.success(achievements);
    }

    // 根据ID获取成就
    @GetMapping("/{id}")
    public Result<Achievement> getAchievementById(@PathVariable Long id) {
        Achievement achievement = achievementService.getAchievementById(id);
        return Result.success(achievement);
    }

    // 发布成就
    @PostMapping
    public Result<Achievement> createAchievement(@RequestBody Achievement achievement) {
        Achievement createdAchievement = achievementService.createAchievement(achievement);
        return Result.success(createdAchievement);
    }

    // 更新成就
    @PutMapping("/{id}")
    public Result<Achievement> updateAchievement(@PathVariable Long id, @RequestBody Achievement achievement) {
        achievement.setId(id);
        Achievement updatedAchievement = achievementService.updateAchievement(achievement);
        return Result.success(updatedAchievement);
    }

    // 删除成就
    @DeleteMapping("/{id}")
    public Result<String> deleteAchievement(@PathVariable Long id) {
        achievementService.deleteAchievement(id);
        return Result.success("成就删除成功");
    }

    // 获取用户的成就
    @GetMapping("/user/{userId}")
    public Result<List<UserAchievement>> getUserAchievements(@PathVariable Long userId) {
        List<UserAchievement> userAchievements = achievementService.getUserAchievements(userId);
        return Result.success(userAchievements);
    }

    // 检查并解锁成就
    @PostMapping("/check-and-unlock/{userId}")
    public Result<String> checkAndUnlockAchievement(@PathVariable Long userId, @RequestParam String type, @RequestParam int value) {
        achievementService.checkAndUnlockAchievement(userId, type, value);
        return Result.success("成就检查完成");
    }
}