package com.hxx.gym.service;

import com.hxx.gym.entity.DietaryAdvice;
import com.hxx.gym.entity.DietaryRecord;
import com.hxx.gym.repository.DietaryAdviceRepository;
import com.hxx.gym.repository.DietaryRecordRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

@Service
public class DietaryAnalysisService {
    
    @Autowired
    private DietaryRecordRepository dietaryRecordRepository;
    
    @Autowired
    private DietaryAdviceRepository dietaryAdviceRepository;
    
    // 分析用户某一天的饮食摄入情况
    public DietaryAnalysis analyzeDailyDiet(Long userId, Date date) {
        // 获取用户的饮食建议
        DietaryAdvice advice = dietaryAdviceRepository.findTopByUserIdOrderByCreateTimeDesc(userId);
        if (advice == null) {
            return null;
        }
        
        // 获取用户当天的饮食记录
        List<DietaryRecord> records = dietaryRecordRepository.findByUserIdAndRecordDate(userId, date);
        
        // 计算实际摄入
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
        
        // 计算摄入比例
        double caloriesRatio = (totalCalories / advice.getDailyCalories()) * 100;
        double proteinRatio = (totalProtein / advice.getProteinIntake()) * 100;
        double carbohydrateRatio = (totalCarbohydrate / advice.getCarbohydrateIntake()) * 100;
        double fatRatio = (totalFat / advice.getFatIntake()) * 100;
        
        // 生成分析结果
        String analysisResult = generateAnalysisResult(advice.getGoalType(), caloriesRatio, proteinRatio, carbohydrateRatio, fatRatio);
        
        return new DietaryAnalysis(
            totalCalories, totalProtein, totalCarbohydrate, totalFat,
            advice.getDailyCalories(), advice.getProteinIntake(), advice.getCarbohydrateIntake(), advice.getFatIntake(),
            caloriesRatio, proteinRatio, carbohydrateRatio, fatRatio,
            analysisResult
        );
    }
    
    // 生成分析结果
    private String generateAnalysisResult(String goalType, double caloriesRatio, double proteinRatio, double carbohydrateRatio, double fatRatio) {
        StringBuilder result = new StringBuilder();
        
        switch (goalType) {
            case "WEIGHT_LOSS":
                result.append("减肥目标分析：\n");
                if (caloriesRatio > 100) {
                    result.append("- 卡路里摄入过高，建议减少高热量食物的摄入。\n");
                } else if (caloriesRatio < 80) {
                    result.append("- 卡路里摄入过低，可能影响身体健康，建议适当增加营养摄入。\n");
                } else {
                    result.append("- 卡路里摄入适中，继续保持。\n");
                }
                
                if (proteinRatio < 90) {
                    result.append("- 蛋白质摄入不足，建议增加瘦肉、鱼类、豆类等高蛋白食物。\n");
                } else {
                    result.append("- 蛋白质摄入充足，有利于保持肌肉量。\n");
                }
                
                if (carbohydrateRatio > 100) {
                    result.append("- 碳水化合物摄入过高，建议选择低GI食物，如粗粮、蔬菜等。\n");
                } else {
                    result.append("- 碳水化合物摄入适中，继续保持。\n");
                }
                
                if (fatRatio > 100) {
                    result.append("- 脂肪摄入过高，建议选择健康脂肪，如橄榄油、坚果等。\n");
                } else {
                    result.append("- 脂肪摄入适中，继续保持。\n");
                }
                break;
                
            case "MUSCLE_GAIN":
                result.append("增肌目标分析：\n");
                if (caloriesRatio < 90) {
                    result.append("- 卡路里摄入不足，建议增加热量摄入以支持肌肉生长。\n");
                } else {
                    result.append("- 卡路里摄入充足，有利于肌肉生长。\n");
                }
                
                if (proteinRatio < 90) {
                    result.append("- 蛋白质摄入不足，建议增加蛋白质摄入，如鸡胸肉、鸡蛋、蛋白粉等。\n");
                } else {
                    result.append("- 蛋白质摄入充足，有利于肌肉修复和生长。\n");
                }
                
                if (carbohydrateRatio < 90) {
                    result.append("- 碳水化合物摄入不足，建议增加复合碳水化合物，如糙米、燕麦等。\n");
                } else {
                    result.append("- 碳水化合物摄入充足，为训练提供能量。\n");
                }
                
                if (fatRatio < 80) {
                    result.append("- 脂肪摄入不足，建议增加健康脂肪，如牛油果、坚果等。\n");
                } else {
                    result.append("- 脂肪摄入适中，继续保持。\n");
                }
                break;
                
            case "SHAPING":
                result.append("塑形目标分析：\n");
                if (caloriesRatio > 100) {
                    result.append("- 卡路里摄入过高，建议适当控制热量摄入。\n");
                } else if (caloriesRatio < 80) {
                    result.append("- 卡路里摄入过低，可能影响身体健康，建议适当增加营养摄入。\n");
                } else {
                    result.append("- 卡路里摄入适中，继续保持。\n");
                }
                
                if (proteinRatio < 90) {
                    result.append("- 蛋白质摄入不足，建议增加蛋白质摄入，保持肌肉量。\n");
                } else {
                    result.append("- 蛋白质摄入充足，有利于保持肌肉量。\n");
                }
                
                if (carbohydrateRatio > 100) {
                    result.append("- 碳水化合物摄入过高，建议选择低GI食物，控制血糖波动。\n");
                } else {
                    result.append("- 碳水化合物摄入适中，继续保持。\n");
                }
                
                if (fatRatio > 100) {
                    result.append("- 脂肪摄入过高，建议选择健康脂肪，控制总脂肪摄入。\n");
                } else {
                    result.append("- 脂肪摄入适中，继续保持。\n");
                }
                break;
                
            default:
                result.append("饮食分析：\n");
                result.append("- 卡路里摄入：").append(caloriesRatio > 100 ? "过高" : caloriesRatio < 80 ? "过低" : "适中").append("\n");
                result.append("- 蛋白质摄入：").append(proteinRatio > 100 ? "过高" : proteinRatio < 80 ? "过低" : "适中").append("\n");
                result.append("- 碳水化合物摄入：").append(carbohydrateRatio > 100 ? "过高" : carbohydrateRatio < 80 ? "过低" : "适中").append("\n");
                result.append("- 脂肪摄入：").append(fatRatio > 100 ? "过高" : fatRatio < 80 ? "过低" : "适中").append("\n");
                break;
        }
        
        return result.toString();
    }
    
    // 饮食分析结果类
    public static class DietaryAnalysis {
        private final double actualCalories;
        private final double actualProtein;
        private final double actualCarbohydrate;
        private final double actualFat;
        private final double recommendedCalories;
        private final double recommendedProtein;
        private final double recommendedCarbohydrate;
        private final double recommendedFat;
        private final double caloriesRatio;
        private final double proteinRatio;
        private final double carbohydrateRatio;
        private final double fatRatio;
        private final String analysisResult;
        
        public DietaryAnalysis(double actualCalories, double actualProtein, double actualCarbohydrate, double actualFat,
                             double recommendedCalories, double recommendedProtein, double recommendedCarbohydrate, double recommendedFat,
                             double caloriesRatio, double proteinRatio, double carbohydrateRatio, double fatRatio,
                             String analysisResult) {
            this.actualCalories = actualCalories;
            this.actualProtein = actualProtein;
            this.actualCarbohydrate = actualCarbohydrate;
            this.actualFat = actualFat;
            this.recommendedCalories = recommendedCalories;
            this.recommendedProtein = recommendedProtein;
            this.recommendedCarbohydrate = recommendedCarbohydrate;
            this.recommendedFat = recommendedFat;
            this.caloriesRatio = caloriesRatio;
            this.proteinRatio = proteinRatio;
            this.carbohydrateRatio = carbohydrateRatio;
            this.fatRatio = fatRatio;
            this.analysisResult = analysisResult;
        }
        
        // Getters
        public double getActualCalories() { return actualCalories; }
        public double getActualProtein() { return actualProtein; }
        public double getActualCarbohydrate() { return actualCarbohydrate; }
        public double getActualFat() { return actualFat; }
        public double getRecommendedCalories() { return recommendedCalories; }
        public double getRecommendedProtein() { return recommendedProtein; }
        public double getRecommendedCarbohydrate() { return recommendedCarbohydrate; }
        public double getRecommendedFat() { return recommendedFat; }
        public double getCaloriesRatio() { return caloriesRatio; }
        public double getProteinRatio() { return proteinRatio; }
        public double getCarbohydrateRatio() { return carbohydrateRatio; }
        public double getFatRatio() { return fatRatio; }
        public String getAnalysisResult() { return analysisResult; }
    }
}