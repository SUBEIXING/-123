package com.hxx.gym.service;

import com.hxx.gym.entity.TrainingFeedback;
import com.hxx.gym.entity.TrainingPlan;
import com.hxx.gym.entity.TrainingPlanDetail;
import com.hxx.gym.repository.TrainingFeedbackRepository;
import com.hxx.gym.repository.TrainingPlanDetailRepository;
import com.hxx.gym.repository.TrainingPlanRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

@Service
public class SmartAdjustmentService {
    
    @Autowired
    private TrainingFeedbackRepository trainingFeedbackRepository;
    
    @Autowired
    private TrainingPlanRepository trainingPlanRepository;
    
    @Autowired
    private TrainingPlanDetailRepository trainingPlanDetailRepository;
    
    // 提交训练反馈
    public TrainingFeedback submitFeedback(TrainingFeedback feedback) {
        feedback.setFeedbackDate(new Date());
        feedback.setCreateTime(new Date());
        feedback.setUpdateTime(new Date());
        TrainingFeedback savedFeedback = trainingFeedbackRepository.save(feedback);
        
        // 自动调整训练计划
        adjustTrainingPlan(savedFeedback);
        
        return savedFeedback;
    }
    
    // 根据用户反馈自动调整训练计划
    private void adjustTrainingPlan(TrainingFeedback feedback) {
        // 获取训练计划
        TrainingPlan plan = trainingPlanRepository.findById(feedback.getPlanId()).orElse(null);
        if (plan == null) {
            return;
        }
        
        // 获取训练计划详情
        List<TrainingPlanDetail> details = trainingPlanDetailRepository.findByPlanId(plan.getId());
        if (details.isEmpty()) {
            return;
        }
        
        // 根据反馈调整训练计划
        adjustPlanBasedOnFeedback(plan, details, feedback);
        
        // 保存调整后的训练计划
        plan.setUpdateTime(new Date());
        trainingPlanRepository.save(plan);
        
        // 保存调整后的训练计划详情
        for (TrainingPlanDetail detail : details) {
            detail.setUpdateTime(new Date());
            trainingPlanDetailRepository.save(detail);
        }
    }
    
    // 根据反馈调整训练计划
    private void adjustPlanBasedOnFeedback(TrainingPlan plan, List<TrainingPlanDetail> details, TrainingFeedback feedback) {
        // 获取难度评分
        Integer difficultyScore = feedback.getDifficultyScore();
        // 获取效果评分
        Integer effectivenessScore = feedback.getEffectivenessScore();
        
        if (difficultyScore == null || effectivenessScore == null) {
            return;
        }
        
        // 根据难度评分调整训练强度
        if (difficultyScore <= 2) {
            // 训练太简单，增加强度
            increaseTrainingIntensity(details);
        } else if (difficultyScore >= 4) {
            // 训练太困难，降低强度
            decreaseTrainingIntensity(details);
        }
        
        // 根据效果评分调整训练内容
        if (effectivenessScore <= 2) {
            // 训练效果不好，调整训练内容
            adjustTrainingContent(details);
        }
    }
    
    // 增加训练强度
    private void increaseTrainingIntensity(List<TrainingPlanDetail> details) {
        for (TrainingPlanDetail detail : details) {
            // 增加训练时长
            if (detail.getDuration() != null) {
                detail.setDuration(detail.getDuration() + 5); // 增加5分钟
            }
            
            // 增加训练内容的强度（通过修改训练内容描述）
            String content = detail.getExerciseContent();
            if (content != null) {
                // 这里可以根据实际情况修改训练内容，增加强度
                // 例如：增加组数、次数、重量等
                detail.setExerciseContent(content + "\n【强度调整】增加了训练强度");
            }
        }
    }
    
    // 降低训练强度
    private void decreaseTrainingIntensity(List<TrainingPlanDetail> details) {
        for (TrainingPlanDetail detail : details) {
            // 减少训练时长
            if (detail.getDuration() != null && detail.getDuration() > 10) {
                detail.setDuration(detail.getDuration() - 5); // 减少5分钟
            }
            
            // 减少训练内容的强度（通过修改训练内容描述）
            String content = detail.getExerciseContent();
            if (content != null) {
                // 这里可以根据实际情况修改训练内容，减少强度
                // 例如：减少组数、次数、重量等
                detail.setExerciseContent(content + "\n【强度调整】降低了训练强度");
            }
        }
    }
    
    // 调整训练内容
    private void adjustTrainingContent(List<TrainingPlanDetail> details) {
        for (TrainingPlanDetail detail : details) {
            // 修改训练内容，增加多样性
            String content = detail.getExerciseContent();
            if (content != null) {
                detail.setExerciseContent(content + "\n【内容调整】优化了训练内容，提高训练效果");
            }
        }
    }
    
    // 获取用户的训练反馈
    public List<TrainingFeedback> getTrainingFeedbackByUserId(Long userId) {
        return trainingFeedbackRepository.findByUserIdOrderByFeedbackDateDesc(userId);
    }
    
    // 获取计划的训练反馈
    public List<TrainingFeedback> getTrainingFeedbackByPlanId(Long planId) {
        return trainingFeedbackRepository.findByPlanIdOrderByFeedbackDateDesc(planId);
    }
    
    // 根据记录ID获取反馈
    public TrainingFeedback getTrainingFeedbackByRecordId(Long recordId) {
        return trainingFeedbackRepository.findByRecordId(recordId);
    }
    
    // 获取用户对特定计划的反馈
    public List<TrainingFeedback> getTrainingFeedbackByUserIdAndPlanId(Long userId, Long planId) {
        return trainingFeedbackRepository.findByUserIdAndPlanIdOrderByFeedbackDateDesc(userId, planId);
    }
    
    // 更新训练反馈
    public TrainingFeedback updateTrainingFeedback(TrainingFeedback feedback) {
        feedback.setUpdateTime(new Date());
        TrainingFeedback updatedFeedback = trainingFeedbackRepository.save(feedback);
        
        // 重新调整训练计划
        adjustTrainingPlan(updatedFeedback);
        
        return updatedFeedback;
    }
    
    // 删除训练反馈
    public void deleteTrainingFeedback(Long id) {
        trainingFeedbackRepository.deleteById(id);
    }
}