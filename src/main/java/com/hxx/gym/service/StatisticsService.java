package com.hxx.gym.service;

import com.hxx.gym.entity.*;
import com.hxx.gym.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class StatisticsService {

    @Autowired
    private TrainingRecordRepository trainingRecordRepository;

    @Autowired
    private TrainingRecordDetailRepository trainingRecordDetailRepository;

    @Autowired
    private BodyDataRepository bodyDataRepository;

    @Autowired
    private FitnessGoalRepository fitnessGoalRepository;

    @Autowired
    private DietaryAdviceRepository dietaryAdviceRepository;

    // 获取用户基本统计数据
    public Map<String, Object> getUserBasicStats(Long userId) {
        // 总训练次数
        Long totalTrainings = trainingRecordRepository.countByUserId(userId);
        
        // 总训练时长（分钟）
        Long totalDuration = trainingRecordRepository.sumDurationByUserId(userId);
        if (totalDuration == null) {
            totalDuration = 0L;
        }
        
        // 平均完成率
        Double avgCompletionRate = trainingRecordRepository.avgCompletionRateByUserId(userId);
        if (avgCompletionRate == null) {
            avgCompletionRate = 0.0;
        }
        
        // 身体数据记录数
        Long bodyDataCount = bodyDataRepository.countByUserId(userId);
        
        // 饮食建议生成次数
        Long dietaryAdviceCount = dietaryAdviceRepository.countByUserId(userId);
        
        Map<String, Object> result = new HashMap<>();
        result.put("totalTrainings", totalTrainings);
        result.put("totalDuration", totalDuration);
        result.put("avgCompletionRate", Math.round(avgCompletionRate));
        result.put("bodyDataCount", bodyDataCount);
        result.put("dietaryAdviceCount", dietaryAdviceCount);
        return result;
    }

    // 获取最近7天的训练记录
    public List<Map<String, Object>> getRecentTrainings(Long userId, int days) {
        LocalDate endDate = LocalDate.now();
        LocalDate startDate = endDate.minusDays(days);
        
        Date start = Date.from(startDate.atStartOfDay(ZoneId.systemDefault()).toInstant());
        Date end = Date.from(endDate.atTime(23, 59, 59).atZone(ZoneId.systemDefault()).toInstant());
        
        List<TrainingRecord> records = trainingRecordRepository.findByUserIdAndExerciseDateBetween(userId, start, end);
        
        return records.stream()
                .collect(Collectors.groupingBy(record -> {
                    LocalDate date = record.getExerciseDate().toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
                    return date.toString();
                }))
                .entrySet().stream()
                .map(entry -> {
                    List<TrainingRecord> dayRecords = entry.getValue();
                    Long dayDuration = dayRecords.stream()
                            .mapToLong(TrainingRecord::getDuration)
                            .sum();
                    
                    Map<String, Object> result = new HashMap<>();
                    result.put("date", entry.getKey());
                    result.put("count", dayRecords.size());
                    result.put("duration", dayDuration);
                    return result;
                })
                .collect(Collectors.toList());
    }

    // 获取身体数据趋势
    public List<Map<String, Object>> getBodyDataTrend(Long userId, int days) {
        LocalDate endDate = LocalDate.now();
        LocalDate startDate = endDate.minusDays(days);
        
        Date start = Date.from(startDate.atStartOfDay(ZoneId.systemDefault()).toInstant());
        Date end = Date.from(endDate.atTime(23, 59, 59).atZone(ZoneId.systemDefault()).toInstant());
        
        List<BodyData> bodyDataList = bodyDataRepository.findByUserIdAndCreateTimeBetweenOrderByCreateTimeAsc(userId, start, end);
        
        return bodyDataList.stream()
                .map(data -> {
                    LocalDate date = data.getCreateTime().toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
                    Map<String, Object> result = new HashMap<>();
                    result.put("date", date.toString());
                    result.put("weight", data.getWeight());
                    result.put("bodyFatRate", data.getBodyFatRate());
                    result.put("muscleMass", data.getMuscleMass());
                    return result;
                })
                .collect(Collectors.toList());
    }

    // 获取训练类型分布
    public List<Map<String, Object>> getExerciseTypeDistribution(Long userId) {
        List<TrainingRecordDetail> details = trainingRecordDetailRepository.findByRecordIdIn(
                trainingRecordRepository.findIdsByUserId(userId)
        );
        
        return details.stream()
                .collect(Collectors.groupingBy(TrainingRecordDetail::getExerciseType, Collectors.counting()))
                .entrySet().stream()
                .map(entry -> {
                    Map<String, Object> result = new HashMap<>();
                    result.put("type", entry.getKey() != null ? entry.getKey() : "其他");
                    result.put("count", entry.getValue());
                    return result;
                })
                .collect(Collectors.toList());
    }

    // 获取肌肉群训练分布
    public List<Map<String, Object>> getMuscleGroupDistribution(Long userId) {
        List<TrainingRecordDetail> details = trainingRecordDetailRepository.findByRecordIdIn(
                trainingRecordRepository.findIdsByUserId(userId)
        );
        
        return details.stream()
                .collect(Collectors.groupingBy(TrainingRecordDetail::getMuscleGroup, Collectors.counting()))
                .entrySet().stream()
                .map(entry -> {
                    Map<String, Object> result = new HashMap<>();
                    result.put("muscleGroup", entry.getKey() != null ? entry.getKey() : "其他");
                    result.put("count", entry.getValue());
                    return result;
                })
                .collect(Collectors.toList());
    }

    // 获取健身目标完成进度
    public Map<String, Object> getFitnessGoalProgress(Long userId) {
        // 获取最新的健身目标
        List<FitnessGoal> goalList = fitnessGoalRepository.findTopByUserIdOrderByCreateTimeDesc(userId);
        FitnessGoal goal = goalList.isEmpty() ? null : goalList.get(0);
        if (goal == null) {
            Map<String, Object> result = new HashMap<>();
            result.put("hasGoal", false);
            result.put("progress", 0);
            result.put("current", 0);
            result.put("target", 0);
            return result;
        }
        
        // 获取最新的身体数据
        BodyData latestBodyData = bodyDataRepository.findTopByUserIdOrderByCreateTimeDesc(userId);
        if (latestBodyData == null) {
            Map<String, Object> result = new HashMap<>();
            result.put("hasGoal", true);
            result.put("goalType", goal.getGoalType());
            result.put("progress", 0);
            result.put("current", 0);
            result.put("target", goal.getGoalType().equals("WEIGHT_LOSS") ? goal.getTargetWeight() : goal.getTargetBodyFatRate());
            result.put("daysRemaining", calculateDaysRemaining(goal.getEndDate()));
            result.put("startDate", goal.getStartDate());
            result.put("endDate", goal.getEndDate());
            return result;
        }
        
        // 计算进度
        double progress = 0.0;
        double current = 0.0;
        double target = 0.0;
        
        if (goal.getGoalType().equals("WEIGHT_LOSS")) {
            current = latestBodyData.getWeight();
            target = goal.getTargetWeight();
            // 获取初始体重（目标创建时的体重）
            BodyData initialBodyData = bodyDataRepository.findTopByUserIdAndCreateTimeBeforeOrderByCreateTimeDesc(
                    userId, goal.getCreateTime()
            );
            if (initialBodyData != null) {
                double initialWeight = initialBodyData.getWeight();
                if (initialWeight > target) {
                    progress = Math.min(100, Math.max(0, ((initialWeight - current) / (initialWeight - target)) * 100));
                }
            }
        } else if (goal.getGoalType().equals("BODY_FAT_LOSS")) {
            current = latestBodyData.getBodyFatRate();
            target = goal.getTargetBodyFatRate();
            // 获取初始体脂率
            BodyData initialBodyData = bodyDataRepository.findTopByUserIdAndCreateTimeBeforeOrderByCreateTimeDesc(
                    userId, goal.getCreateTime()
            );
            if (initialBodyData != null) {
                double initialFatRate = initialBodyData.getBodyFatRate();
                if (initialFatRate > target) {
                    progress = Math.min(100, Math.max(0, ((initialFatRate - current) / (initialFatRate - target)) * 100));
                }
            }
        } else if (goal.getGoalType().equals("MUSCLE_GAIN")) {
            // 对于增肌目标，使用肌肉量作为计算依据
            if (latestBodyData.getMuscleMass() != null) {
                current = latestBodyData.getMuscleMass();
                // 假设增肌目标的目标值为当前肌肉量的110%
                target = current * 1.1;
                // 获取初始肌肉量
                BodyData initialBodyData = bodyDataRepository.findTopByUserIdAndCreateTimeBeforeOrderByCreateTimeDesc(
                        userId, goal.getCreateTime()
                );
                if (initialBodyData != null && initialBodyData.getMuscleMass() != null) {
                    double initialMuscleMass = initialBodyData.getMuscleMass();
                    if (initialMuscleMass < target) {
                        progress = Math.min(100, Math.max(0, ((current - initialMuscleMass) / (target - initialMuscleMass)) * 100));
                    }
                }
            }
        } else if (goal.getGoalType().equals("SHAPING")) {
            // 对于塑形目标，使用体脂率作为计算依据
            current = latestBodyData.getBodyFatRate();
            target = goal.getTargetBodyFatRate();
            // 获取初始体脂率
            BodyData initialBodyData = bodyDataRepository.findTopByUserIdAndCreateTimeBeforeOrderByCreateTimeDesc(
                    userId, goal.getCreateTime()
            );
            if (initialBodyData != null) {
                double initialFatRate = initialBodyData.getBodyFatRate();
                if (initialFatRate > target) {
                    progress = Math.min(100, Math.max(0, ((initialFatRate - current) / (initialFatRate - target)) * 100));
                }
            }
        }
        
        Map<String, Object> result = new HashMap<>();
        result.put("hasGoal", true);
        result.put("goalType", goal.getGoalType());
        result.put("progress", Math.round(progress));
        result.put("current", Math.round(current * 10) / 10.0);
        result.put("target", target);
        result.put("daysRemaining", calculateDaysRemaining(goal.getEndDate()));
        result.put("startDate", goal.getStartDate());
        result.put("endDate", goal.getEndDate());
        return result;
    }
    
    // 计算剩余天数
    private int calculateDaysRemaining(Date endDate) {
        if (endDate == null) {
            return 0;
        }
        Date today = new Date();
        long diff = endDate.getTime() - today.getTime();
        return (int) (diff / (1000 * 60 * 60 * 24));
    }
}
