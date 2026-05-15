package com.hxx.gym.service;

import com.hxx.gym.entity.BodyData;
import com.hxx.gym.entity.FitnessGoal;
import com.hxx.gym.entity.TrainingPlan;
import com.hxx.gym.entity.TrainingPlanDetail;
import com.hxx.gym.repository.BodyDataRepository;
import com.hxx.gym.repository.FitnessGoalRepository;
import com.hxx.gym.repository.TrainingPlanDetailRepository;
import com.hxx.gym.repository.TrainingPlanRepository;
import com.hxx.gym.util.TrainingPlanGenerator;
import com.hxx.gym.controller.TrainingPlanController;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

@Service
public class TrainingPlanService {
    
    @Autowired
    private TrainingPlanRepository trainingPlanRepository;
    
    @Autowired
    private TrainingPlanDetailRepository trainingPlanDetailRepository;
    
    @Autowired
    private BodyDataRepository bodyDataRepository;
    
    @Autowired
    private FitnessGoalRepository fitnessGoalRepository;
    
    // 生成训练计划
    public TrainingPlan generateTrainingPlan(TrainingPlan trainingPlan, List<TrainingPlanDetail> details) {
        trainingPlan.setStatus("ACTIVE");
        trainingPlan.setCreateTime(new Date());
        trainingPlan.setUpdateTime(new Date());
        TrainingPlan savedPlan = trainingPlanRepository.save(trainingPlan);
        
        for (TrainingPlanDetail detail : details) {
            detail.setPlanId(savedPlan.getId());
            detail.setCreateTime(new Date());
            trainingPlanDetailRepository.save(detail);
        }
        
        return savedPlan;
    }
    
    // 基于用户身体数据和健身目标生成个性化训练计划
    public TrainingPlan generatePersonalizedTrainingPlan(Long userId) {
        // 获取用户最新的身体数据
        List<BodyData> bodyDataList = bodyDataRepository.findByUserIdOrderByCreateTimeDesc(userId);
        if (bodyDataList.isEmpty()) {
            throw new RuntimeException("用户尚未录入身体数据");
        }
        BodyData latestBodyData = bodyDataList.get(0);
        
        // 获取用户的健身目标（使用最新创建的目标）
        List<FitnessGoal> fitnessGoalList = fitnessGoalRepository.findTopByUserIdOrderByCreateTimeDesc(userId);
        FitnessGoal fitnessGoal = fitnessGoalList.isEmpty() ? null : fitnessGoalList.get(0);
        if (fitnessGoal == null) {
            throw new RuntimeException("用户尚未设置健身目标");
        }
        
        // 使用训练计划生成器生成计划
        TrainingPlan plan = TrainingPlanGenerator.generatePlan(latestBodyData, fitnessGoal);
        TrainingPlan savedPlan = trainingPlanRepository.save(plan);
        
        // 生成训练计划详情
        List<TrainingPlanDetail> details = TrainingPlanGenerator.generatePlanDetails(savedPlan.getId(), latestBodyData, fitnessGoal);
        for (TrainingPlanDetail detail : details) {
            trainingPlanDetailRepository.save(detail);
        }
        
        return savedPlan;
    }
    
    // 获取用户训练计划列表
    public List<TrainingPlan> getTrainingPlansByUserId(Long userId) {
        return trainingPlanRepository.findByUserIdOrderByCreateTimeDesc(userId);
    }
    
    // 获取训练计划详情
    public TrainingPlan getTrainingPlanById(Long id) {
        return trainingPlanRepository.findById(id).orElse(null);
    }
    
    // 获取训练计划的详细内容
    public List<TrainingPlanDetail> getTrainingPlanDetails(Long planId) {
        return trainingPlanDetailRepository.findByPlanId(planId);
    }
    
    // 更新训练计划
    public TrainingPlan updateTrainingPlan(TrainingPlan trainingPlan) {
        trainingPlan.setUpdateTime(new Date());
        return trainingPlanRepository.save(trainingPlan);
    }
    
    // 创建自定义训练计划
    public TrainingPlan createCustomTrainingPlan(TrainingPlan trainingPlan, List<TrainingPlanController.CustomPlanDetail> customDetails) {
        trainingPlan.setStatus("ACTIVE");
        trainingPlan.setCreateTime(new Date());
        trainingPlan.setUpdateTime(new Date());
        TrainingPlan savedPlan = trainingPlanRepository.save(trainingPlan);
        
        // 处理自定义详情
        for (TrainingPlanController.CustomPlanDetail customDetail : customDetails) {
            TrainingPlanDetail detail = new TrainingPlanDetail();
            detail.setPlanId(savedPlan.getId());
            detail.setDayOfWeek(customDetail.getDayOfWeek());
            detail.setDuration(customDetail.getDuration());
            
            // 构建训练内容字符串
            StringBuilder contentBuilder = new StringBuilder();
            if (customDetail.getExercises() != null && !customDetail.getExercises().isEmpty()) {
                for (TrainingPlanController.ExerciseItem exercise : customDetail.getExercises()) {
                    contentBuilder.append("• ").append(exercise.getName());
                    if (exercise.getSets() != null && exercise.getReps() != null) {
                        contentBuilder.append(" - ").append(exercise.getSets()).append("组 x ").append(exercise.getReps()).append("次");
                    }
                    if (exercise.getWeight() != null && exercise.getWeight() > 0) {
                        contentBuilder.append(" @ ").append(exercise.getWeight()).append("kg");
                    }
                    if (exercise.getRestTime() != null && exercise.getRestTime() > 0) {
                        contentBuilder.append(" (休息").append(exercise.getRestTime()).append("秒)");
                    }
                    contentBuilder.append("\n");
                }
            } else {
                contentBuilder.append(customDetail.getExerciseContent());
            }
            
            detail.setExerciseContent(contentBuilder.toString());
            detail.setCreateTime(new Date());
            trainingPlanDetailRepository.save(detail);
        }
        
        return savedPlan;
    }
    
    // 删除训练计划
    public void deleteTrainingPlan(Long id) {
        // 先删除训练计划详情
        List<TrainingPlanDetail> details = trainingPlanDetailRepository.findByPlanId(id);
        for (TrainingPlanDetail detail : details) {
            trainingPlanDetailRepository.delete(detail);
        }
        // 再删除训练计划
        trainingPlanRepository.deleteById(id);
    }
}