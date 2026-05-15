package com.hxx.gym.user.service;

import com.hxx.gym.user.entity.Achievement;
import com.hxx.gym.user.entity.UserAchievement;
import com.hxx.gym.user.mapper.AchievementMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

@Service
public class AchievementService {

    @Autowired
    private AchievementMapper achievementMapper;

    // 获取所有成就
    public List<Achievement> getAllAchievements() {
        return achievementMapper.getAllAchievements();
    }

    // 根据ID获取成就
    public Achievement getAchievementById(Long id) {
        return achievementMapper.getAchievementById(id);
    }

    // 发布成就
    public Achievement createAchievement(Achievement achievement) {
        Date now = new Date();
        achievement.setCreateTime(now);
        achievement.setUpdateTime(now);
        achievementMapper.insertAchievement(achievement);
        return achievement;
    }

    // 更新成就
    public Achievement updateAchievement(Achievement achievement) {
        achievement.setUpdateTime(new Date());
        achievementMapper.updateAchievement(achievement);
        return achievement;
    }

    // 删除成就
    public void deleteAchievement(Long id) {
        achievementMapper.deleteAchievement(id);
    }

    // 获取用户的成就
    public List<UserAchievement> getUserAchievements(Long userId) {
        return achievementMapper.getUserAchievements(userId);
    }

    // 检查用户是否已解锁成就
    public boolean hasUnlockedAchievement(Long userId, Long achievementId) {
        return achievementMapper.hasUnlockedAchievement(userId, achievementId) > 0;
    }

    // 解锁成就
    public UserAchievement unlockAchievement(Long userId, Long achievementId) {
        // 检查是否已经解锁
        if (hasUnlockedAchievement(userId, achievementId)) {
            return null;
        }

        // 创建新的用户成就记录
        UserAchievement userAchievement = new UserAchievement();
        userAchievement.setUserId(userId);
        userAchievement.setAchievementId(achievementId);
        userAchievement.setUnlockTime(new Date());
        userAchievement.setCreateTime(new Date());
        userAchievement.setUpdateTime(new Date());
        achievementMapper.insertUserAchievement(userAchievement);
        return userAchievement;
    }

    // 检查并解锁成就
    public void checkAndUnlockAchievement(Long userId, String type, int value) {
        List<Achievement> achievements = getAllAchievements();
        for (Achievement achievement : achievements) {
            if (achievement.getType().equals(type)) {
                String condition = achievement.getCondition();
                if (checkCondition(condition, value)) {
                    unlockAchievement(userId, achievement.getId());
                }
            }
        }
    }

    // 检查条件是否满足
    private boolean checkCondition(String condition, int value) {
        try {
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
                int target = Integer.parseInt(condition);
                return value >= target;
            }
        } catch (NumberFormatException e) {
            return false;
        }
    }
}