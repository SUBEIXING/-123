package com.hxx.gym.service;

import com.hxx.gym.entity.Achievement;
import com.hxx.gym.entity.UserAchievement;
import com.hxx.gym.repository.AchievementRepository;
import com.hxx.gym.repository.UserAchievementRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

@Service
public class AchievementService {

    @Autowired
    private AchievementRepository achievementRepository;

    @Autowired
    private UserAchievementRepository userAchievementRepository;

    // 管理员发布成就
    public Achievement createAchievement(Achievement achievement) {
        achievement.setCreateTime(new Date());
        achievement.setUpdateTime(new Date());
        return achievementRepository.save(achievement);
    }

    // 更新成就
    public Achievement updateAchievement(Achievement achievement) {
        achievement.setUpdateTime(new Date());
        return achievementRepository.save(achievement);
    }

    // 删除成就
    public void deleteAchievement(Long id) {
        achievementRepository.deleteById(id);
    }

    // 获取所有成就
    public List<Achievement> getAllAchievements() {
        return achievementRepository.findAll();
    }

    // 根据类型获取成就
    public List<Achievement> getAchievementsByType(String type) {
        return achievementRepository.findByType(type);
    }

    // 根据ID获取成就
    public Achievement getAchievementById(Long id) {
        return achievementRepository.findById(id).orElse(null);
    }

    // 检查用户是否已解锁某成就
    public boolean hasUnlockedAchievement(Long userId, Long achievementId) {
        UserAchievement userAchievement = userAchievementRepository.findByUserIdAndAchievementId(userId, achievementId);
        return userAchievement != null;
    }

    // 用户解锁成就
    public UserAchievement unlockAchievement(Long userId, Long achievementId) {
        // 检查是否已经解锁
        if (hasUnlockedAchievement(userId, achievementId)) {
            return userAchievementRepository.findByUserIdAndAchievementId(userId, achievementId);
        }

        // 创建新的用户成就记录
        UserAchievement userAchievement = new UserAchievement();
        userAchievement.setUserId(userId);
        userAchievement.setAchievementId(achievementId);
        userAchievement.setUnlockTime(new Date());
        userAchievement.setCreateTime(new Date());
        userAchievement.setUpdateTime(new Date());
        return userAchievementRepository.save(userAchievement);
    }

    // 获取用户已解锁的成就
    public List<UserAchievement> getUserAchievements(Long userId) {
        return userAchievementRepository.findByUserId(userId);
    }

    // 批量检查并解锁用户成就
    public void checkAndUnlockAchievements(Long userId, String type, int value) {
        List<Achievement> achievements = achievementRepository.findByType(type);
        for (Achievement achievement : achievements) {
            // 解析条件并检查是否满足
            if (checkCondition(achievement.getCondition(), value)) {
                unlockAchievement(userId, achievement.getId());
            }
        }
    }

    // 检查条件是否满足
    private boolean checkCondition(String condition, int value) {
        try {
            // 简单的条件解析，例如 ">=10"
            if (condition.startsWith(">=")) {
                int target = Integer.parseInt(condition.substring(2));
                return value >= target;
            } else if (condition.startsWith(">")) {
                int target = Integer.parseInt(condition.substring(1));
                return value > target;
            } else if (condition.startsWith("<=")) {
                int target = Integer.parseInt(condition.substring(2));
                return value <= target;
            } else if (condition.startsWith("<")) {
                int target = Integer.parseInt(condition.substring(1));
                return value < target;
            } else if (condition.startsWith("==")) {
                int target = Integer.parseInt(condition.substring(2));
                return value == target;
            } else {
                // 默认为等于
                int target = Integer.parseInt(condition);
                return value == target;
            }
        } catch (Exception e) {
            return false;
        }
    }
}