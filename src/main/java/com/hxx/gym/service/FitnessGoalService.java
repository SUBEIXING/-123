package com.hxx.gym.service;

import com.hxx.gym.entity.FitnessGoal;
import com.hxx.gym.repository.FitnessGoalRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

@Service
public class FitnessGoalService {
    
    @Autowired
    private FitnessGoalRepository fitnessGoalRepository;
    
    // 设置健身目标
    public FitnessGoal setFitnessGoal(FitnessGoal fitnessGoal) {
        fitnessGoal.setCreateTime(new Date());
        fitnessGoal.setUpdateTime(new Date());
        return fitnessGoalRepository.save(fitnessGoal);
    }
    
    // 获取用户健身目标
    public FitnessGoal getFitnessGoalByUserId(Long userId) {
        List<FitnessGoal> goals = fitnessGoalRepository.findByUserIdOrderByCreateTimeDesc(userId);
        return goals.isEmpty() ? null : goals.get(0);
    }
    
    // 更新健身目标
    public FitnessGoal updateFitnessGoal(FitnessGoal fitnessGoal) {
        fitnessGoal.setUpdateTime(new Date());
        return fitnessGoalRepository.save(fitnessGoal);
    }
}