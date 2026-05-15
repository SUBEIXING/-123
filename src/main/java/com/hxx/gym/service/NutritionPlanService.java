package com.hxx.gym.service;

import com.hxx.gym.entity.BodyData;
import com.hxx.gym.entity.FitnessGoal;
import com.hxx.gym.entity.NutritionPlan;
import com.hxx.gym.entity.NutritionPlanDetail;
import com.hxx.gym.repository.BodyDataRepository;
import com.hxx.gym.repository.FitnessGoalRepository;
import com.hxx.gym.repository.NutritionPlanDetailRepository;
import com.hxx.gym.repository.NutritionPlanRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

@Service
public class NutritionPlanService {
    
    @Autowired
    private NutritionPlanRepository nutritionPlanRepository;
    
    @Autowired
    private NutritionPlanDetailRepository nutritionPlanDetailRepository;
    
    @Autowired
    private BodyDataRepository bodyDataRepository;
    
    @Autowired
    private FitnessGoalRepository fitnessGoalRepository;
    
    // 生成营养计划
    public NutritionPlan generateNutritionPlan(Long userId) {
        // 获取用户最新的身体数据
        List<BodyData> bodyDataList = bodyDataRepository.findByUserIdOrderByCreateTimeDesc(userId);
        if (bodyDataList.isEmpty()) {
            throw new RuntimeException("用户尚未录入身体数据");
        }
        BodyData latestBodyData = bodyDataList.get(0);
        
        // 获取用户的健身目标
        List<FitnessGoal> fitnessGoalList = fitnessGoalRepository.findTopByUserIdOrderByCreateTimeDesc(userId);
        FitnessGoal fitnessGoal = fitnessGoalList.isEmpty() ? null : fitnessGoalList.get(0);
        if (fitnessGoal == null) {
            throw new RuntimeException("用户尚未设置健身目标");
        }
        
        // 计算每日营养需求
        NutritionNeeds nutritionNeeds = calculateNutritionNeeds(latestBodyData, fitnessGoal);
        
        // 创建营养计划
        NutritionPlan plan = new NutritionPlan();
        plan.setUserId(userId);
        plan.setPlanName("个性化营养计划_" + new Date().getTime());
        plan.setPlanDescription("根据用户身体数据和健身目标生成的个性化营养计划");
        plan.setGoalType(fitnessGoal.getGoalType());
        plan.setDailyCalories(nutritionNeeds.getDailyCalories());
        plan.setProteinIntake(nutritionNeeds.getProteinIntake());
        plan.setCarbohydrateIntake(nutritionNeeds.getCarbohydrateIntake());
        plan.setFatIntake(nutritionNeeds.getFatIntake());
        plan.setStartDate(new Date());
        plan.setEndDate(new Date(System.currentTimeMillis() + 90L * 24 * 60 * 60 * 1000)); // 90天
        plan.setStatus("ACTIVE");
        plan.setCreateTime(new Date());
        plan.setUpdateTime(new Date());
        
        NutritionPlan savedPlan = nutritionPlanRepository.save(plan);
        
        // 生成营养计划详情
        generateNutritionPlanDetails(savedPlan, nutritionNeeds);
        
        return savedPlan;
    }
    
    // 计算营养需求
    private NutritionNeeds calculateNutritionNeeds(BodyData bodyData, FitnessGoal fitnessGoal) {
        // 基础代谢率 (BMR) 计算
        double bmr;
        if (bodyData.getGender() != null && bodyData.getGender().equals("female")) {
            // 女性 BMR 计算公式: 655 + (9.6 × 体重kg) + (1.8 × 身高cm) - (4.7 × 年龄)
            bmr = 655 + (9.6 * bodyData.getWeight()) + (1.8 * bodyData.getHeight()) - (4.7 * bodyData.getAge());
        } else {
            // 男性 BMR 计算公式: 66 + (13.7 × 体重kg) + (5 × 身高cm) - (6.8 × 年龄)
            bmr = 66 + (13.7 * bodyData.getWeight()) + (5 * bodyData.getHeight()) - (6.8 * bodyData.getAge());
        }
        
        // 活动水平系数
        double activityFactor = 1.55; // 中等活动水平
        
        // 每日总消耗热量
        double dailyCalories = bmr * activityFactor;
        
        // 根据目标调整热量
        String goalType = fitnessGoal.getGoalType();
        if (goalType != null) {
            switch (goalType) {
                case "WEIGHT_LOSS":
                    dailyCalories -= 500; // 每天减少500卡路里
                    break;
                case "MUSCLE_GAIN":
                    dailyCalories += 500; // 每天增加500卡路里
                    break;
                case "SHAPING":
                    // 保持热量平衡
                    break;
            }
        }
        
        // 计算宏量营养素需求
        // 蛋白质: 1.6-2.2g/kg体重
        double proteinIntake = bodyData.getWeight() * 1.8;
        // 碳水化合物: 4-6g/kg体重
        double carbohydrateIntake = bodyData.getWeight() * 5;
        // 脂肪: 0.8-1.2g/kg体重
        double fatIntake = bodyData.getWeight() * 1.0;
        
        return new NutritionNeeds(
            (int) dailyCalories,
            proteinIntake,
            carbohydrateIntake,
            fatIntake
        );
    }
    
    // 生成营养计划详情
    private void generateNutritionPlanDetails(NutritionPlan plan, NutritionNeeds nutritionNeeds) {
        // 餐次分配比例
        double breakfastRatio = 0.25;
        double lunchRatio = 0.35;
        double dinnerRatio = 0.30;
        double snackRatio = 0.10;
        
        // 每日各餐营养分配
        double breakfastCalories = nutritionNeeds.getDailyCalories() * breakfastRatio;
        double lunchCalories = nutritionNeeds.getDailyCalories() * lunchRatio;
        double dinnerCalories = nutritionNeeds.getDailyCalories() * dinnerRatio;
        double snackCalories = nutritionNeeds.getDailyCalories() * snackRatio;
        
        // 宏量营养素分配比例（蛋白质:碳水化合物:脂肪）
        double proteinRatio = 0.30;
        double carbohydrateRatio = 0.50;
        double fatRatio = 0.20;
        
        // 为每个星期的每一天生成餐单
        for (int day = 1; day <= 7; day++) {
            // 早餐
            NutritionPlanDetail breakfast = new NutritionPlanDetail();
            breakfast.setPlanId(plan.getId());
            breakfast.setDayOfWeek(day);
            breakfast.setMealType("BREAKFAST");
            breakfast.setCalories(breakfastCalories);
            breakfast.setProtein(breakfastCalories * proteinRatio / 4); // 蛋白质每克4卡路里
            breakfast.setCarbohydrate(breakfastCalories * carbohydrateRatio / 4); // 碳水化合物每克4卡路里
            breakfast.setFat(breakfastCalories * fatRatio / 9); // 脂肪每克9卡路里
            breakfast.setFoodSuggestions(getBreakfastSuggestions(plan.getGoalType()));
            breakfast.setCreateTime(new Date());
            breakfast.setUpdateTime(new Date());
            nutritionPlanDetailRepository.save(breakfast);
            
            // 午餐
            NutritionPlanDetail lunch = new NutritionPlanDetail();
            lunch.setPlanId(plan.getId());
            lunch.setDayOfWeek(day);
            lunch.setMealType("LUNCH");
            lunch.setCalories(lunchCalories);
            lunch.setProtein(lunchCalories * proteinRatio / 4);
            lunch.setCarbohydrate(lunchCalories * carbohydrateRatio / 4);
            lunch.setFat(lunchCalories * fatRatio / 9);
            lunch.setFoodSuggestions(getLunchSuggestions(plan.getGoalType()));
            lunch.setCreateTime(new Date());
            lunch.setUpdateTime(new Date());
            nutritionPlanDetailRepository.save(lunch);
            
            // 晚餐
            NutritionPlanDetail dinner = new NutritionPlanDetail();
            dinner.setPlanId(plan.getId());
            dinner.setDayOfWeek(day);
            dinner.setMealType("DINNER");
            dinner.setCalories(dinnerCalories);
            dinner.setProtein(dinnerCalories * proteinRatio / 4);
            dinner.setCarbohydrate(dinnerCalories * carbohydrateRatio / 4);
            dinner.setFat(dinnerCalories * fatRatio / 9);
            dinner.setFoodSuggestions(getDinnerSuggestions(plan.getGoalType()));
            dinner.setCreateTime(new Date());
            dinner.setUpdateTime(new Date());
            nutritionPlanDetailRepository.save(dinner);
            
            // 加餐
            NutritionPlanDetail snack = new NutritionPlanDetail();
            snack.setPlanId(plan.getId());
            snack.setDayOfWeek(day);
            snack.setMealType("SNACK");
            snack.setCalories(snackCalories);
            snack.setProtein(snackCalories * proteinRatio / 4);
            snack.setCarbohydrate(snackCalories * carbohydrateRatio / 4);
            snack.setFat(snackCalories * fatRatio / 9);
            snack.setFoodSuggestions(getSnackSuggestions(plan.getGoalType()));
            snack.setCreateTime(new Date());
            snack.setUpdateTime(new Date());
            nutritionPlanDetailRepository.save(snack);
        }
    }
    
    // 获取早餐建议
    private String getBreakfastSuggestions(String goalType) {
        switch (goalType) {
            case "WEIGHT_LOSS":
                return "燕麦粥、鸡蛋、牛奶、水果（如苹果、蓝莓）";
            case "MUSCLE_GAIN":
                return "全麦面包、鸡蛋、牛奶、香蕉、坚果";
            case "SHAPING":
                return "燕麦粥、鸡蛋、牛奶、水果、坚果";
            default:
                return "燕麦粥、鸡蛋、牛奶、水果";
        }
    }
    
    // 获取午餐建议
    private String getLunchSuggestions(String goalType) {
        switch (goalType) {
            case "WEIGHT_LOSS":
                return "鸡胸肉、糙米、蔬菜沙拉、橄榄油";
            case "MUSCLE_GAIN":
                return "鸡胸肉、糙米、蔬菜、牛油果";
            case "SHAPING":
                return "鸡胸肉、糙米、蔬菜沙拉、橄榄油";
            default:
                return "鸡胸肉、糙米、蔬菜";
        }
    }
    
    // 获取晚餐建议
    private String getDinnerSuggestions(String goalType) {
        switch (goalType) {
            case "WEIGHT_LOSS":
                return "鱼肉、蔬菜、红薯";
            case "MUSCLE_GAIN":
                return "鱼肉、糙米、蔬菜、坚果";
            case "SHAPING":
                return "鱼肉、蔬菜、红薯";
            default:
                return "鱼肉、蔬菜";
        }
    }
    
    // 获取加餐建议
    private String getSnackSuggestions(String goalType) {
        switch (goalType) {
            case "WEIGHT_LOSS":
                return "希腊酸奶、水果、坚果";
            case "MUSCLE_GAIN":
                return "蛋白质奶昔、坚果、水果";
            case "SHAPING":
                return "希腊酸奶、水果、坚果";
            default:
                return "希腊酸奶、水果";
        }
    }
    
    // 获取用户营养计划列表
    public List<NutritionPlan> getNutritionPlansByUserId(Long userId) {
        return nutritionPlanRepository.findByUserIdOrderByCreateTimeDesc(userId);
    }
    
    // 获取营养计划详情
    public NutritionPlan getNutritionPlanById(Long id) {
        return nutritionPlanRepository.findById(id).orElse(null);
    }
    
    // 获取营养计划的详细内容
    public List<NutritionPlanDetail> getNutritionPlanDetails(Long planId) {
        return nutritionPlanDetailRepository.findByPlanId(planId);
    }
    
    // 更新营养计划
    public NutritionPlan updateNutritionPlan(NutritionPlan nutritionPlan) {
        nutritionPlan.setUpdateTime(new Date());
        return nutritionPlanRepository.save(nutritionPlan);
    }
    
    // 手动创建营养计划（教练发布）
    public NutritionPlan createNutritionPlan(NutritionPlan plan) {
        plan.setCreateTime(new Date());
        plan.setUpdateTime(new Date());
        if (plan.getStatus() == null) {
            plan.setStatus("ACTIVE");
        }
        return nutritionPlanRepository.save(plan);
    }

    // 批量保存营养计划详情
    public List<NutritionPlanDetail> saveNutritionPlanDetails(List<NutritionPlanDetail> details) {
        for (NutritionPlanDetail detail : details) {
            detail.setCreateTime(new Date());
            detail.setUpdateTime(new Date());
        }
        return nutritionPlanDetailRepository.saveAll(details);
    }

    // 删除营养计划
    public void deleteNutritionPlan(Long id) {
        // 先删除营养计划详情
        List<NutritionPlanDetail> details = nutritionPlanDetailRepository.findByPlanId(id);
        for (NutritionPlanDetail detail : details) {
            nutritionPlanDetailRepository.delete(detail);
        }
        // 再删除营养计划
        nutritionPlanRepository.deleteById(id);
    }
    
    // 内部类：营养需求
    private static class NutritionNeeds {
        private int dailyCalories;
        private double proteinIntake;
        private double carbohydrateIntake;
        private double fatIntake;
        
        public NutritionNeeds(int dailyCalories, double proteinIntake, double carbohydrateIntake, double fatIntake) {
            this.dailyCalories = dailyCalories;
            this.proteinIntake = proteinIntake;
            this.carbohydrateIntake = carbohydrateIntake;
            this.fatIntake = fatIntake;
        }
        
        public int getDailyCalories() {
            return dailyCalories;
        }
        
        public double getProteinIntake() {
            return proteinIntake;
        }
        
        public double getCarbohydrateIntake() {
            return carbohydrateIntake;
        }
        
        public double getFatIntake() {
            return fatIntake;
        }
    }
}