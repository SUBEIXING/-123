package com.hxx.gym.training.service.impl;

import com.hxx.gym.common.cache.RedisCacheUtil;
import com.hxx.gym.training.entity.TrainingPlan;
import com.hxx.gym.training.entity.TrainingRecord;
import com.hxx.gym.training.service.TrainingPlanService;
import com.hxx.gym.training.service.TrainingProgressService;
import com.hxx.gym.training.service.TrainingRecordService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.text.SimpleDateFormat;
import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

@Service
public class TrainingProgressServiceImpl implements TrainingProgressService {

    @Autowired
    private TrainingPlanService trainingPlanService;

    @Autowired
    private TrainingRecordService trainingRecordService;

    @Autowired(required = false)
    private RedisCacheUtil cacheUtil;

    private static final String CACHE_PROGRESS = "training_progress:";

    @Override
    public Object calculateProgress(Long userId) {
        // 获取用户的所有训练计划
        List<TrainingPlan> plans = trainingPlanService.getPlansByUser(userId);
        
        // 获取用户的所有训练记录
        List<TrainingRecord> records = trainingRecordService.getRecordsByUser(userId);
        
        // 计算总计划天数
        int totalDays = 0;
        for (TrainingPlan plan : plans) {
            if (plan.getWeekCount() != null) {
                totalDays += plan.getWeekCount() * 7;
            }
        }
        
        // 计算已完成的训练天数（去重）
        Set<String> completedDates = records.stream()
                .map(record -> {
                    if (record.getExerciseDate() != null) {
                        return new SimpleDateFormat("yyyy-MM-dd").format(record.getExerciseDate());
                    }
                    return null;
                })
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());
        int completedDays = completedDates.size();
        
        // 计算连续训练天数
        int consecutiveDays = calculateConsecutiveDays(completedDates);
        
        // 获取最近训练日期
        String lastTrainingDate = null;
        if (!records.isEmpty()) {
            records.sort(Comparator.comparing(TrainingRecord::getExerciseDate,
                    Comparator.nullsLast(Comparator.naturalOrder())).reversed());
            TrainingRecord lastRecord = records.get(0);
            if (lastRecord.getExerciseDate() != null) {
                lastTrainingDate = new SimpleDateFormat("yyyy-MM-dd").format(lastRecord.getExerciseDate());
            }
        }
        
        // 计算完成率
        int completionRate = 0;
        if (totalDays > 0) {
            completionRate = (int) ((double) completedDays / totalDays * 100);
        }
        
        // 计算总体进度
        int progress = completionRate;
        
        // 构建返回结果
        Map<String, Object> result = new HashMap<>();
        result.put("progress", progress);
        result.put("completedDays", completedDays);
        result.put("totalDays", totalDays);
        result.put("consecutiveDays", consecutiveDays);
        result.put("lastTrainingDate", lastTrainingDate);
        result.put("completionRate", completionRate);
        
        // 缓存训练进度（7天过期）
        cacheProgress(userId, progress);
        
        return result;
    }

    /**
     * 缓存训练进度
     */
    private void cacheProgress(Long userId, Integer progress) {
        if (cacheUtil != null) {
            cacheUtil.set(CACHE_PROGRESS + userId, progress, 7, TimeUnit.DAYS);
        }
    }
    
    // 计算连续训练天数
    private int calculateConsecutiveDays(Set<String> completedDates) {
        if (completedDates.isEmpty()) {
            return 0;
        }
        
        // 将日期字符串转换为Date对象并排序
        List<Date> dates = completedDates.stream()
                .map(dateStr -> {
                    try {
                        return new SimpleDateFormat("yyyy-MM-dd").parse(dateStr);
                    } catch (Exception e) {
                        return null;
                    }
                })
                .filter(Objects::nonNull)
                .sorted(Comparator.reverseOrder())
                .collect(Collectors.toList());
        
        if (dates.isEmpty()) {
            return 0;
        }
        
        int consecutiveDays = 1;
        Date currentDate = new Date();
        // 调整到当天的开始时间
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(currentDate);
        calendar.set(Calendar.HOUR_OF_DAY, 0);
        calendar.set(Calendar.MINUTE, 0);
        calendar.set(Calendar.SECOND, 0);
        calendar.set(Calendar.MILLISECOND, 0);
        currentDate = calendar.getTime();
        
        // 检查最近的训练日期是否是今天或昨天
        Date latestDate = dates.get(0);
        calendar.setTime(latestDate);
        calendar.set(Calendar.HOUR_OF_DAY, 0);
        calendar.set(Calendar.MINUTE, 0);
        calendar.set(Calendar.SECOND, 0);
        calendar.set(Calendar.MILLISECOND, 0);
        latestDate = calendar.getTime();
        
        long diff = currentDate.getTime() - latestDate.getTime();
        long daysDiff = diff / (1000 * 60 * 60 * 24);
        
        if (daysDiff > 1) {
            // 如果最近的训练不是今天或昨天，连续天数为0
            return 0;
        }
        
        // 计算连续天数
        for (int i = 0; i < dates.size() - 1; i++) {
            calendar.setTime(dates.get(i));
            calendar.set(Calendar.HOUR_OF_DAY, 0);
            calendar.set(Calendar.MINUTE, 0);
            calendar.set(Calendar.SECOND, 0);
            calendar.set(Calendar.MILLISECOND, 0);
            Date date1 = calendar.getTime();
            
            calendar.setTime(dates.get(i + 1));
            calendar.set(Calendar.HOUR_OF_DAY, 0);
            calendar.set(Calendar.MINUTE, 0);
            calendar.set(Calendar.SECOND, 0);
            calendar.set(Calendar.MILLISECOND, 0);
            Date date2 = calendar.getTime();
            
            diff = date1.getTime() - date2.getTime();
            daysDiff = diff / (1000 * 60 * 60 * 24);
            
            if (daysDiff == 1) {
                consecutiveDays++;
            } else {
                break;
            }
        }
        
        return consecutiveDays;
    }
}
