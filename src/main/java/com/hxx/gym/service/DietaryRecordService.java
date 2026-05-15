package com.hxx.gym.service;

import com.hxx.gym.entity.DietaryRecord;
import com.hxx.gym.repository.DietaryRecordRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

@Service
public class DietaryRecordService {
    
    @Autowired
    private DietaryRecordRepository dietaryRecordRepository;
    
    // 保存饮食记录
    public DietaryRecord saveDietaryRecord(DietaryRecord record) {
        record.setCreateTime(new Date());
        record.setUpdateTime(new Date());
        return dietaryRecordRepository.save(record);
    }
    
    // 更新饮食记录
    public DietaryRecord updateDietaryRecord(DietaryRecord record) {
        record.setUpdateTime(new Date());
        return dietaryRecordRepository.save(record);
    }
    
    // 删除饮食记录
    public void deleteDietaryRecord(Long id) {
        dietaryRecordRepository.deleteById(id);
    }
    
    // 根据ID获取饮食记录
    public DietaryRecord getDietaryRecordById(Long id) {
        return dietaryRecordRepository.findById(id).orElse(null);
    }
    
    // 获取用户某一天的饮食记录
    public List<DietaryRecord> getDietaryRecordsByDate(Long userId, Date date) {
        return dietaryRecordRepository.findByUserIdAndRecordDate(userId, date);
    }
    
    // 获取用户某一日期范围内的饮食记录
    public List<DietaryRecord> getDietaryRecordsByDateRange(Long userId, Date startDate, Date endDate) {
        return dietaryRecordRepository.findByUserIdAndRecordDateBetween(userId, startDate, endDate);
    }
    
    // 获取用户所有饮食记录
    public List<DietaryRecord> getAllDietaryRecords(Long userId) {
        return dietaryRecordRepository.findByUserIdOrderByRecordDateDesc(userId);
    }
    
    // 计算用户某一天的营养摄入总和
    public NutritionalSummary calculateDailyNutrition(Long userId, Date date) {
        List<DietaryRecord> records = dietaryRecordRepository.findByUserIdAndRecordDate(userId, date);
        
        double totalCalories = 0;
        double totalProtein = 0;
        double totalCarbohydrate = 0;
        double totalFat = 0;
        
        for (DietaryRecord record : records) {
            totalCalories += record.getCalories() != null ? record.getCalories() : 0;
            totalProtein += record.getProtein() != null ? record.getProtein() : 0;
            totalCarbohydrate += record.getCarbohydrate() != null ? record.getCarbohydrate() : 0;
            totalFat += record.getFat() != null ? record.getFat() : 0;
        }
        
        return new NutritionalSummary(totalCalories, totalProtein, totalCarbohydrate, totalFat, records.size());
    }
    
    // 营养摄入摘要内部类
    public static class NutritionalSummary {
        private final double totalCalories;
        private final double totalProtein;
        private final double totalCarbohydrate;
        private final double totalFat;
        private final int recordCount;
        
        public NutritionalSummary(double totalCalories, double totalProtein, double totalCarbohydrate, double totalFat, int recordCount) {
            this.totalCalories = totalCalories;
            this.totalProtein = totalProtein;
            this.totalCarbohydrate = totalCarbohydrate;
            this.totalFat = totalFat;
            this.recordCount = recordCount;
        }
        
        public double getTotalCalories() {
            return totalCalories;
        }
        
        public double getTotalProtein() {
            return totalProtein;
        }
        
        public double getTotalCarbohydrate() {
            return totalCarbohydrate;
        }
        
        public double getTotalFat() {
            return totalFat;
        }
        
        public int getRecordCount() {
            return recordCount;
        }
    }
}