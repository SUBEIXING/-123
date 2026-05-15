package com.hxx.gym.user.schedule;

import com.hxx.gym.user.entity.User;
import com.hxx.gym.user.mapper.UserMapper;
import com.hxx.gym.user.service.AchievementService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.concurrent.TimeUnit;

@Component
public class UserScheduledTasks {
    private static final Logger log = LoggerFactory.getLogger(UserScheduledTasks.class);

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private AchievementService achievementService;

    /**
     * 每天凌晨4点检查用户成就
     * 检查项：
     * 1. 注册满7天 -> "一周坚持"成就
     * 2. 注册满30天 -> "月度达人"成就
     * 3. 注册满90天 -> "季度之星"成就
     * 4. 完善个人资料 -> "信息完善"成就
     * 5. 绑定教练 -> "找到导师"成就
     */
    @Scheduled(cron = "${scheduling.user.achievement-check-cron}")
    public void checkAchievements() {
        log.info("========== 开始用户成就检查 ==========");
        long startTime = System.currentTimeMillis();

        try {
            List<User> users = userMapper.selectList(null);
            log.info("共检查 {} 位用户", users.size());

            int totalUnlocked = 0;
            for (User user : users) {
                try {
                    int unlocked = checkUserAchievements(user);
                    totalUnlocked += unlocked;
                } catch (Exception e) {
                    log.error("检查用户 {} 成就失败: {}", user.getId(), e.getMessage());
                }
            }

            long elapsed = System.currentTimeMillis() - startTime;
            log.info("========== 成就检查完成，共解锁 {} 项成就，耗时 {}ms ==========",
                    totalUnlocked, elapsed);
        } catch (Exception e) {
            log.error("成就检查任务执行失败: {}", e.getMessage(), e);
        }
    }

    private int checkUserAchievements(User user) {
        int unlocked = 0;
        Long userId = user.getId();

        // 1. 检查注册天数成就
        unlocked += checkRegistrationDaysAchievements(user);

        // 2. 检查资料完善度成就
        unlocked += checkProfileCompletionAchievements(user);

        // 3. 检查教练绑定成就
        unlocked += checkTrainerBindingAchievements(user);

        return unlocked;
    }

    private int checkRegistrationDaysAchievements(User user) {
        int unlocked = 0;
        Long userId = user.getId();
        Date createTime = user.getCreateTime();

        if (createTime == null) return 0;

        long daysSinceRegistration = TimeUnit.MILLISECONDS.toDays(
                System.currentTimeMillis() - createTime.getTime());

        // 成就ID说明（根据数据库中预定义的成就）:
        // 1 - 一周坚持 (注册满7天)
        // 2 - 月度达人 (注册满30天)
        // 3 - 季度之星 (注册满90天)

        if (daysSinceRegistration >= 7) {
            if (achievementService.unlockAchievement(userId, 1L) != null) {
                log.info("用户 {} 解锁成就: 一周坚持", userId);
                unlocked++;
            }
        }
        if (daysSinceRegistration >= 30) {
            if (achievementService.unlockAchievement(userId, 2L) != null) {
                log.info("用户 {} 解锁成就: 月度达人", userId);
                unlocked++;
            }
        }
        if (daysSinceRegistration >= 90) {
            if (achievementService.unlockAchievement(userId, 3L) != null) {
                log.info("用户 {} 解锁成就: 季度之星", userId);
                unlocked++;
            }
        }

        return unlocked;
    }

    private int checkProfileCompletionAchievements(User user) {
        int unlocked = 0;
        Long userId = user.getId();

        // 成就ID 4 - 信息完善 (填写了姓名、手机号、邮箱)
        boolean hasProfile = user.getRealName() != null && !user.getRealName().isEmpty()
                && user.getPhone() != null && !user.getPhone().isEmpty()
                && user.getEmail() != null && !user.getEmail().isEmpty();

        if (hasProfile) {
            if (achievementService.unlockAchievement(userId, 4L) != null) {
                log.info("用户 {} 解锁成就: 信息完善", userId);
                unlocked++;
            }
        }

        return unlocked;
    }

    private int checkTrainerBindingAchievements(User user) {
        int unlocked = 0;
        Long userId = user.getId();

        // 成就ID 5 - 找到导师 (绑定了教练)
        if (user.getTrainerId() != null && user.getTrainerId() > 0) {
            if (achievementService.unlockAchievement(userId, 5L) != null) {
                log.info("用户 {} 解锁成就: 找到导师", userId);
                unlocked++;
            }
        }

        return unlocked;
    }
}
