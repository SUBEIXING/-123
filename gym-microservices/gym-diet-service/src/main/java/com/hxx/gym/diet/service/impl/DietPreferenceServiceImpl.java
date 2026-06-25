package com.hxx.gym.diet.service.impl;

import com.hxx.gym.diet.entity.DietPreference;
import com.hxx.gym.diet.mapper.DietPreferenceMapper;
import com.hxx.gym.diet.service.DietPreferenceService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.annotation.PostConstruct;
import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.Statement;
import java.util.Date;

@Service
public class DietPreferenceServiceImpl implements DietPreferenceService {

    @Autowired
    private DietPreferenceMapper preferenceMapper;
    
    @Autowired
    private DataSource dataSource;
    
    // 初始化表结构
    @PostConstruct
    public void init() {
        createTables();
    }
    
    private void createTables() {
        try (Connection conn = dataSource.getConnection();
             Statement stmt = conn.createStatement()) {
            
            // 创建饮食偏好表
            String createDietPreferenceTable = "CREATE TABLE IF NOT EXISTS diet_preference (id BIGINT PRIMARY KEY AUTO_INCREMENT, user_id BIGINT NOT NULL, diet_type VARCHAR(50), cuisine_preference VARCHAR(100), allergies VARCHAR(200), dislike_foods VARCHAR(200), is_vegetarian TINYINT DEFAULT 0, meals_per_day INT DEFAULT 3, snacks_preference VARCHAR(50), hydration_goal INT DEFAULT 2000, notes TEXT, create_time DATETIME DEFAULT CURRENT_TIMESTAMP, update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP, INDEX idx_user_id (user_id))";
            stmt.executeUpdate(createDietPreferenceTable);
            
            // 创建饮食记录表
            String createDietaryRecordTable = "CREATE TABLE IF NOT EXISTS dietary_record (id BIGINT PRIMARY KEY AUTO_INCREMENT, user_id BIGINT NOT NULL, meal_type VARCHAR(50) NOT NULL, food_name VARCHAR(100) NOT NULL, calories DOUBLE, protein DOUBLE, carbohydrate DOUBLE, fat DOUBLE, servings DOUBLE DEFAULT 1, record_date DATETIME DEFAULT CURRENT_TIMESTAMP, notes TEXT, create_time DATETIME DEFAULT CURRENT_TIMESTAMP, update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP, INDEX idx_user_id (user_id), INDEX idx_record_date (record_date))";
            stmt.executeUpdate(createDietaryRecordTable);
            
            // 创建饮食分析表
            String createDietAnalysisTable = "CREATE TABLE IF NOT EXISTS diet_analysis (id BIGINT PRIMARY KEY AUTO_INCREMENT, user_id BIGINT NOT NULL, analysis_date DATE NOT NULL, total_calories DOUBLE, total_protein DOUBLE, total_carbohydrate DOUBLE, total_fat DOUBLE, avg_calories_per_day DOUBLE, protein_percentage DOUBLE, carb_percentage DOUBLE, fat_percentage DOUBLE, meal_count INT, analysis_result TEXT, suggestions TEXT, create_time DATETIME DEFAULT CURRENT_TIMESTAMP, INDEX idx_user_id (user_id), INDEX idx_analysis_date (analysis_date))";
            stmt.executeUpdate(createDietAnalysisTable);

            // 创建饮食建议表
            String createDietaryAdviceTable = "CREATE TABLE IF NOT EXISTS dietary_advice (id BIGINT PRIMARY KEY AUTO_INCREMENT, user_id BIGINT NOT NULL, goal_type VARCHAR(50), training_plan VARCHAR(200), preference VARCHAR(200), daily_calories INT, protein_intake DOUBLE, carbohydrate_intake DOUBLE, fat_intake DOUBLE, advice_content TEXT, create_time DATETIME DEFAULT CURRENT_TIMESTAMP, update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP, INDEX idx_user_id (user_id))";
            stmt.executeUpdate(createDietaryAdviceTable);

            System.out.println("数据库表创建成功");
        } catch (Exception e) {
            e.printStackTrace();
            System.out.println("数据库表创建失败: " + e.getMessage());
        }
    }

    @Override
    public void savePreference(DietPreference preference) {
        try {
            preference.setCreateTime(new Date());
            preference.setUpdateTime(new Date());
            preferenceMapper.insert(preference);
        } catch (Exception e) {
            e.printStackTrace();
            throw new RuntimeException("保存饮食偏好失败，请稍后重试");
        }
    }

    @Override
    public DietPreference getPreferenceByUserId(Long userId) {
        return preferenceMapper.findByUserId(userId);
    }

    @Override
    public DietPreference getPreferenceById(Long id) {
        return preferenceMapper.selectById(id);
    }

    @Override
    public void updatePreference(DietPreference preference) {
        preference.setUpdateTime(new Date());
        preferenceMapper.updateById(preference);
    }

    @Override
    public void deletePreference(Long id) {
        preferenceMapper.deleteById(id);
    }
}