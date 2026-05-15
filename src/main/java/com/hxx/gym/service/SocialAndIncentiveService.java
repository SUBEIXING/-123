package com.hxx.gym.service;

import com.hxx.gym.entity.Achievement;
import com.hxx.gym.entity.TrainingRecord;
import com.hxx.gym.entity.UserAchievement;
import com.hxx.gym.repository.AchievementRepository;
import com.hxx.gym.repository.TrainingRecordRepository;
import com.hxx.gym.repository.UserAchievementRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

@Service
public class SocialAndIncentiveService {
    
    @Autowired
    private AchievementRepository achievementRepository;
    
    @Autowired
    private UserAchievementRepository userAchievementRepository;
    
    @Autowired
    private TrainingRecordRepository trainingRecordRepository;
    
    // 初始化成就数据
    public void initAchievements() {
        // 检查是否已有成就数据
        if (achievementRepository.count() > 0) {
            return;
        }
        
        // 创建训练相关成就
        createAchievement("初出茅庐", "完成第一次训练", "training", "完成1次训练", "icon1.png");
        createAchievement("坚持不懈", "连续训练7天", "training", "连续训练7天", "icon2.png");
        createAchievement("训练达人", "完成50次训练", "training", "完成50次训练", "icon3.png");
        createAchievement("健身大师", "完成100次训练", "training", "完成100次训练", "icon4.png");
        
        // 创建营养相关成就
        createAchievement("健康饮食", "连续7天记录饮食", "nutrition", "连续7天记录饮食", "icon5.png");
        createAchievement("营养专家", "记录50次饮食", "nutrition", "记录50次饮食", "icon6.png");
        
        // 创建连续打卡成就
        createAchievement("连续打卡3天", "连续3天完成训练", "streak", "连续3天完成训练", "icon7.png");
        createAchievement("连续打卡14天", "连续14天完成训练", "streak", "连续14天完成训练", "icon8.png");
        createAchievement("连续打卡30天", "连续30天完成训练", "streak", "连续30天完成训练", "icon9.png");
    }
    
    // 创建成就
    private void createAchievement(String name, String description, String type, String condition, String icon) {
        Achievement achievement = new Achievement();
        achievement.setAchievementName(name);
        achievement.setDescription(description);
        achievement.setType(type);
        achievement.setCondition(condition);
        achievement.setIcon(icon);
        achievement.setCreateTime(new Date());
        achievement.setUpdateTime(new Date());
        achievementRepository.save(achievement);
    }
    
    // 检查并解锁成就
    public void checkAndUnlockAchievements(Long userId) {
        // 获取用户的训练记录
        List<TrainingRecord> records = trainingRecordRepository.findByUserId(userId);
        int trainingCount = records.size();
        
        // 检查训练次数成就
        checkTrainingCountAchievements(userId, trainingCount);
        
        // 检查连续训练成就
        checkStreakAchievements(userId, records);
    }
    
    // 检查训练次数成就
    private void checkTrainingCountAchievements(Long userId, int trainingCount) {
        if (trainingCount >= 1) {
            unlockAchievement(userId, "初出茅庐");
        }
        if (trainingCount >= 50) {
            unlockAchievement(userId, "训练达人");
        }
        if (trainingCount >= 100) {
            unlockAchievement(userId, "健身大师");
        }
    }
    
    // 检查连续训练成就
    private void checkStreakAchievements(Long userId, List<TrainingRecord> records) {
        if (records.isEmpty()) {
            return;
        }
        
        // 计算连续训练天数
        int streakDays = calculateStreakDays(records);
        
        if (streakDays >= 3) {
            unlockAchievement(userId, "连续打卡3天");
        }
        if (streakDays >= 7) {
            unlockAchievement(userId, "坚持不懈");
        }
        if (streakDays >= 14) {
            unlockAchievement(userId, "连续打卡14天");
        }
        if (streakDays >= 30) {
            unlockAchievement(userId, "连续打卡30天");
        }
    }
    
    // 计算连续训练天数
    private int calculateStreakDays(List<TrainingRecord> records) {
        if (records.isEmpty()) {
            return 0;
        }
        
        // 按训练日期排序
        records.sort((r1, r2) -> r2.getExerciseDate().compareTo(r1.getExerciseDate()));
        
        int streakDays = 1;
        Date lastDate = records.get(0).getExerciseDate();
        
        for (int i = 1; i < records.size(); i++) {
            Date currentDate = records.get(i).getExerciseDate();
            long diffInDays = (lastDate.getTime() - currentDate.getTime()) / (1000 * 60 * 60 * 24);
            
            if (diffInDays == 1) {
                streakDays++;
                lastDate = currentDate;
            } else if (diffInDays > 1) {
                break;
            }
        }
        
        return streakDays;
    }
    
    // 解锁成就
    private void unlockAchievement(Long userId, String achievementName) {
        // 获取成就
        Achievement achievement = achievementRepository.findByAchievementName(achievementName);
        if (achievement == null) {
            return;
        }
        
        // 检查用户是否已解锁该成就
        UserAchievement userAchievement = userAchievementRepository.findByUserIdAndAchievementId(userId, achievement.getId());
        if (userAchievement != null) {
            return;
        }
        
        // 解锁成就
        userAchievement = new UserAchievement();
        userAchievement.setUserId(userId);
        userAchievement.setAchievementId(achievement.getId());
        userAchievement.setUnlockTime(new Date());
        userAchievement.setCreateTime(new Date());
        userAchievement.setUpdateTime(new Date());
        userAchievementRepository.save(userAchievement);
    }
    
    // 获取用户已解锁的成就
    public List<UserAchievement> getUserAchievements(Long userId) {
        return userAchievementRepository.findByUserId(userId);
    }
    
    // 获取所有成就
    public List<Achievement> getAllAchievements() {
        return achievementRepository.findAll();
    }
    
    // 获取用户未解锁的成就
    public List<Achievement> getUnlockedAchievements(Long userId) {
        List<Achievement> allAchievements = achievementRepository.findAll();
        List<UserAchievement> userAchievements = userAchievementRepository.findByUserId(userId);
        
        // 过滤掉已解锁的成就
        return allAchievements.stream()
                .filter(achievement -> {
                    for (UserAchievement userAchievement : userAchievements) {
                        if (userAchievement.getAchievementId().equals(achievement.getId())) {
                            return false;
                        }
                    }
                    return true;
                })
                .collect(java.util.stream.Collectors.toList());
    }
    
    // 分享训练记录
    public String shareTrainingRecord(Long recordId) {
        // 这里可以实现分享功能，例如生成分享链接或分享内容
        // 暂时返回一个示例分享链接
        return "https://gym-app.com/share/record/" + recordId;
    }
    
    // 分享训练计划
    public String shareTrainingPlan(Long planId) {
        // 这里可以实现分享功能，例如生成分享链接或分享内容
        // 暂时返回一个示例分享链接
        return "https://gym-app.com/share/plan/" + planId;
    }
}