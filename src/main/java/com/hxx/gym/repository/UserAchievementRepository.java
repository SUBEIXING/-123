package com.hxx.gym.repository;

import com.hxx.gym.entity.UserAchievement;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface UserAchievementRepository extends JpaRepository<UserAchievement, Long> {
    // 根据用户ID获取已解锁的成就
    List<UserAchievement> findByUserId(Long userId);
    
    // 检查用户是否已解锁某成就
    UserAchievement findByUserIdAndAchievementId(Long userId, Long achievementId);
    
    // 根据成就ID获取解锁该成就的用户
    List<UserAchievement> findByAchievementId(Long achievementId);
}