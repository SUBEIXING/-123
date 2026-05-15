package com.hxx.gym.service;

import com.hxx.gym.entity.TrainingProgress;
import com.hxx.gym.entity.TrainingRecord;
import com.hxx.gym.repository.TrainingProgressRepository;
import com.hxx.gym.repository.TrainingRecordRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;
import java.util.concurrent.TimeUnit;

@Service
public class TrainingProgressService {
    
    @Autowired
    private TrainingProgressRepository trainingProgressRepository;
    
    @Autowired
    private TrainingRecordRepository trainingRecordRepository;
    
    // 计算并更新训练进度
    public TrainingProgress calculateAndUpdateProgress(Long userId, Long planId) {
        // 获取该计划的所有训练记录
        List<TrainingRecord> records = trainingRecordRepository.findByPlanId(planId);
        
        // 获取或创建训练进度记录
        TrainingProgress progress = trainingProgressRepository.findByUserIdAndPlanId(userId, planId);
        if (progress == null) {
            progress = new TrainingProgress();
            progress.setUserId(userId);
            progress.setPlanId(planId);
            progress.setCreateTime(new Date());
        }
        
        // 计算已完成的训练天数
        int completedDays = records.size();
        // 假设总训练天数为90天（可根据实际情况调整）
        int totalDays = 90;
        // 计算进度百分比
        int progressPercentage = Math.min((completedDays * 100) / totalDays, 100);
        
        // 计算连续训练天数
        int consecutiveDays = calculateConsecutiveDays(records);
        
        // 更新训练进度
        progress.setProgress(progressPercentage);
        progress.setCompletedDays(completedDays);
        progress.setTotalDays(totalDays);
        progress.setConsecutiveDays(consecutiveDays);
        
        // 更新最近训练日期
        if (!records.isEmpty()) {
            TrainingRecord lastRecord = records.get(records.size() - 1);
            progress.setLastTrainingDate(lastRecord.getExerciseDate());
        }
        
        progress.setUpdateTime(new Date());
        return trainingProgressRepository.save(progress);
    }
    
    // 计算连续训练天数
    private int calculateConsecutiveDays(List<TrainingRecord> records) {
        if (records.isEmpty()) {
            return 0;
        }
        
        // 按训练日期排序（假设已经按日期排序）
        records.sort((r1, r2) -> r1.getExerciseDate().compareTo(r2.getExerciseDate()));
        
        int consecutiveDays = 1;
        Date lastDate = records.get(0).getExerciseDate();
        
        for (int i = 1; i < records.size(); i++) {
            Date currentDate = records.get(i).getExerciseDate();
            long diffInDays = TimeUnit.DAYS.convert(
                currentDate.getTime() - lastDate.getTime(), TimeUnit.MILLISECONDS);
            
            if (diffInDays == 1) {
                consecutiveDays++;
            } else if (diffInDays > 1) {
                consecutiveDays = 1;
            }
            
            lastDate = currentDate;
        }
        
        return consecutiveDays;
    }
    
    // 获取用户的训练进度
    public TrainingProgress getTrainingProgress(Long userId, Long planId) {
        return trainingProgressRepository.findByUserIdAndPlanId(userId, planId);
    }
    
    // 获取用户的所有训练进度
    public List<TrainingProgress> getTrainingProgressByUserId(Long userId) {
        return trainingProgressRepository.findByUserId(userId);
    }
    
    // 获取计划的训练进度
    public List<TrainingProgress> getTrainingProgressByPlanId(Long planId) {
        return trainingProgressRepository.findByPlanId(planId);
    }
    
    // 更新训练进度
    public TrainingProgress updateTrainingProgress(TrainingProgress progress) {
        progress.setUpdateTime(new Date());
        return trainingProgressRepository.save(progress);
    }
}