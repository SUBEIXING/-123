package com.hxx.gym.service;

import com.hxx.gym.entity.TrainingRecord;
import com.hxx.gym.entity.TrainingRecordDetail;
import com.hxx.gym.repository.TrainingRecordRepository;
import com.hxx.gym.repository.TrainingRecordDetailRepository;
import com.hxx.gym.util.RedisUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

@Service
public class TrainingRecordService {
    
    @Autowired
    private TrainingRecordRepository trainingRecordRepository;
    
    @Autowired
    private TrainingRecordDetailRepository trainingRecordDetailRepository;
    
    @Autowired
    private RedisUtil redisUtil;
    
    // 录入训练记录
    public TrainingRecord createTrainingRecord(TrainingRecord record) {
        record.setCreateTime(new Date());
        TrainingRecord savedRecord = trainingRecordRepository.save(record);
        
        // 计算并缓存训练进度
        calculateAndCacheTrainingProgress(record.getUserId());
        
        return savedRecord;
    }
    
    // 保存训练记录详情
    public TrainingRecordDetail saveTrainingRecordDetail(TrainingRecordDetail detail) {
        if (detail.getCreateTime() == null) {
            detail.setCreateTime(new Date());
        }
        return trainingRecordDetailRepository.save(detail);
    }
    
    // 批量保存训练记录详情
    public List<TrainingRecordDetail> saveTrainingRecordDetails(List<TrainingRecordDetail> details) {
        details.forEach(detail -> {
            if (detail.getCreateTime() == null) {
                detail.setCreateTime(new Date());
            }
        });
        return trainingRecordDetailRepository.saveAll(details);
    }
    
    // 根据训练记录ID获取详情列表
    public List<TrainingRecordDetail> getTrainingRecordDetails(Long recordId) {
        return trainingRecordDetailRepository.findByRecordId(recordId);
    }
    
    // 获取用户训练记录列表
    public List<TrainingRecord> getTrainingRecordsByUserId(Long userId) {
        return trainingRecordRepository.findByUserId(userId);
    }
    
    // 获取训练计划的训练记录
    public List<TrainingRecord> getTrainingRecordsByPlanId(Long planId) {
        return trainingRecordRepository.findByPlanId(planId);
    }
    
    // 计算并缓存训练进度
    private void calculateAndCacheTrainingProgress(Long userId) {
        try {
            // 获取用户所有训练记录
            List<TrainingRecord> records = trainingRecordRepository.findByUserId(userId);
            if (records.isEmpty()) {
                redisUtil.cacheTrainingProgress(userId, 0);
                return;
            }
            
            // 简单计算进度：已完成训练天数 / 总训练天数 * 100
            // 这里假设每个训练记录代表一天的训练
            int completedDays = records.size();
            // 假设总训练天数为90天（可根据实际情况调整）
            int totalDays = 90;
            int progress = Math.min((completedDays * 100) / totalDays, 100);
            
            // 缓存训练进度
            redisUtil.cacheTrainingProgress(userId, progress);
        } catch (Exception e) {
            // Redis连接失败时不影响训练记录的保存
            System.err.println("Redis连接失败，训练进度缓存失败: " + e.getMessage());
        }
    }
    
    // 获取用户训练进度
    public int getTrainingProgress(Long userId) {
        try {
            return redisUtil.getTrainingProgress(userId);
        } catch (Exception e) {
            // Redis连接失败时返回默认值
            System.err.println("Redis连接失败，获取训练进度失败: " + e.getMessage());
            return 0;
        }
    }
    
    // 根据ID获取训练记录
    public TrainingRecord getTrainingRecordById(Long id) {
        return trainingRecordRepository.findById(id).orElse(null);
    }
    
    // 更新训练记录
    public TrainingRecord updateTrainingRecord(TrainingRecord record) {
        return trainingRecordRepository.save(record);
    }
}