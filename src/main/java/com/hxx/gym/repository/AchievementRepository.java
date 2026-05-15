package com.hxx.gym.repository;

import com.hxx.gym.entity.Achievement;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AchievementRepository extends JpaRepository<Achievement, Long> {
    // 根据类型获取成就
    List<Achievement> findByType(String type);
    
    // 根据名称获取成就
    Achievement findByAchievementName(String achievementName);
}