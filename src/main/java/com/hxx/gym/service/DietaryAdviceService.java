package com.hxx.gym.service;

import com.hxx.gym.entity.DietaryAdvice;
import com.hxx.gym.entity.FitnessGoal;
import com.hxx.gym.entity.DietaryPreference;
import com.hxx.gym.repository.DietaryAdviceRepository;
import com.hxx.gym.repository.FitnessGoalRepository;
import com.hxx.gym.repository.DietaryPreferenceRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;
import java.util.Random;

@Service
public class DietaryAdviceService {
    
    @Autowired
    private DietaryAdviceRepository dietaryAdviceRepository;
    
    @Autowired
    private FitnessGoalRepository fitnessGoalRepository;
    
    @Autowired
    private DietaryPreferenceRepository dietaryPreferenceRepository;
    
    // 随机数生成器
    private final Random random = new Random();
    
    // 不同目标类型的饮食建议模板
    private final List<String> WEIGHT_LOSS_ADVICES = List.of(
        "1. 早餐：燕麦粥+煮鸡蛋+蓝莓\n2. 午餐：烤鸡胸肉+糙米饭+西兰花\n3. 晚餐：香煎三文鱼+蒸红薯+菠菜\n4. 加餐：原味希腊酸奶+杏仁\n5. 每天至少喝8杯水\n6. 避免高糖饮料和加工食品\n7. 每餐保证摄入蛋白质和膳食纤维",
        "1. 早餐：全麦吐司+牛油果+水煮蛋\n2. 午餐：瘦牛肉+荞麦面+混合蔬菜\n3. 晚餐：虾仁+玉米+芦笋\n4. 加餐：苹果+花生酱\n5. 每天保证1500-1800卡路里\n6. 减少精制碳水化合物摄入\n7. 增加蛋白质摄入以保持肌肉量",
        "1. 早餐：小米粥+水煮蛋+香蕉\n2. 午餐：白切鸡+糙米饭+青菜\n3. 晚餐：清蒸鱼+土豆泥+胡萝卜\n4. 加餐：橘子+腰果\n5. 饮食规律，定时定量\n6. 多吃富含膳食纤维的食物\n7. 控制脂肪摄入量，选择健康脂肪",
        "1. 早餐：蛋白质奶昔+全麦饼干\n2. 午餐：烤火鸡肉+糙米+花椰菜\n3. 晚餐：豆腐+紫薯+芥蓝\n4. 加餐：草莓+希腊酸奶\n5. 避免油炸食品和高盐食物\n6. 多喝水，促进新陈代谢\n7. 保证充足的睡眠，有利于减脂",
        "1. 早餐：燕麦粥+坚果+猕猴桃\n2. 午餐：瘦猪肉+藜麦+番茄\n3. 晚餐：烤鳕鱼+南瓜+圆白菜\n4. 加餐：胡萝卜条+鹰嘴豆泥\n5. 控制碳水化合物摄入，选择低GI食物\n6. 增加有氧运动，提高脂肪燃烧\n7. 保持良好的心态，避免压力性进食"
    );
    
    private final List<String> MUSCLE_GAIN_ADVICES = List.of(
        "1. 早餐：蛋白质煎饼+香蕉+牛奶\n2. 午餐：牛排+白米饭+烤蔬菜\n3. 晚餐：鸡胸肉+甜土豆+青菜\n4. 加餐：蛋白质奶昔+燕麦棒\n5. 每天保证2500-3000卡路里\n6. 蛋白质摄入量：1.6-2.2g/kg体重\n7. 碳水化合物：4-6g/kg体重\n8. 脂肪：0.8-1g/kg体重",
        "1. 早餐：煎蛋+全麦面包+牛油果\n2. 午餐：烤羊排+糙米+西兰花\n3. 晚餐：三文鱼+意大利面+菠菜\n4. 加餐：希腊酸奶+坚果+蜂蜜\n5. 每3小时进食一次，保证肌肉持续生长\n6. 训练前后补充碳水化合物和蛋白质\n7. 保证充足的睡眠，有利于肌肉恢复",
        "1. 早餐：燕麦粥+蛋白粉+蓝莓\n2. 午餐：牛肉汉堡+红薯条+沙拉\n3. 晚餐：火鸡肉+藜麦+胡萝卜\n4. 加餐：花生酱+香蕉+全麦吐司\n5. 多吃富含优质蛋白质的食物\n6. 增加复合碳水化合物摄入\n7. 补充足够的水分，促进代谢",
        "1. 早餐：水煮蛋+牛奶+苹果\n2. 午餐：烤鸡胸肉+白米饭+芦笋\n3. 晚餐：虾仁+糙米+花椰菜\n4. 加餐：蛋白质奶昔+香蕉\n5. 保证每天摄入足够的热量盈余\n6. 补充必要的维生素和矿物质\n7. 坚持力量训练，刺激肌肉生长",
        "1. 早餐：全麦粥+鸡蛋+草莓\n2. 午餐：瘦猪肉+荞麦面+番茄\n3. 晚餐：豆腐+甜土豆+青菜\n4. 加餐：坚果+酸奶\n5. 合理安排饮食时间，训练前2小时进食\n6. 训练后30分钟内补充蛋白质\n7. 避免过度饮酒和吸烟"
    );
    
    private final List<String> SHAPING_ADVICES = List.of(
        "1. 早餐：燕麦粥+鸡蛋+橙子\n2. 午餐：烤鸡胸肉+糙米饭+混合蔬菜\n3. 晚餐：清蒸鱼+土豆+西兰花\n4. 加餐：希腊酸奶+蓝莓\n5. 每天保证2000-2200卡路里\n6. 均衡摄入蛋白质、碳水化合物和脂肪\n7. 结合力量训练和有氧运动",
        "1. 早餐：全麦吐司+牛油果+水煮蛋\n2. 午餐：瘦牛肉+荞麦面+胡萝卜\n3. 晚餐：虾仁+玉米+青菜\n4. 加餐：苹果+杏仁\n5. 控制热量摄入，保持收支平衡\n6. 多吃富含膳食纤维的食物\n7. 每周进行4-5次训练，包括力量和有氧",
        "1. 早餐：蛋白质奶昔+香蕉\n2. 午餐：烤火鸡肉+糙米+花椰菜\n3. 晚餐：豆腐+紫薯+菠菜\n4. 加餐：草莓+希腊酸奶\n5. 饮食多样化，避免单一食物\n6. 补充足够的水分，促进代谢\n7. 保证充足的睡眠，有利于身体恢复",
        "1. 早餐：小米粥+水煮蛋+猕猴桃\n2. 午餐：白切鸡+糙米饭+芥蓝\n3. 晚餐：烤鳕鱼+南瓜+圆白菜\n4. 加餐：橘子+腰果\n5. 每餐保证蛋白质摄入\n6. 选择健康的烹饪方式，如蒸、煮、烤\n7. 保持良好的体态，注意姿势",
        "1. 早餐：燕麦粥+坚果+蜂蜜\n2. 午餐：牛排+白米饭+西兰花\n3. 晚餐：三文鱼+意大利面+芦笋\n4. 加餐：花生酱+全麦饼干\n5. 控制碳水化合物摄入，选择低GI食物\n6. 增加核心训练，塑造完美身材\n7. 保持乐观的心态，坚持训练"
    );
    
    // 生成饮食建议
    public DietaryAdvice generateDietaryAdvice(DietaryAdvice advice) {
        // 设置基本信息
        advice.setCreateTime(new Date());
        advice.setUpdateTime(new Date());
        
        // 获取用户的健身目标
        String goalType = null;
        List<FitnessGoal> fitnessGoalList = fitnessGoalRepository.findTopByUserIdOrderByCreateTimeDesc(advice.getUserId());
        FitnessGoal fitnessGoal = fitnessGoalList.isEmpty() ? null : fitnessGoalList.get(0);
        
        if (fitnessGoal != null) {
            // 根据用户的实际健身目标
            goalType = fitnessGoal.getGoalType();
            System.out.println("根据用户健身目标生成饮食建议: " + goalType);
        } else {
            // 如果用户没有设置健身目标，随机选择
            String[] goalTypes = {"WEIGHT_LOSS", "MUSCLE_GAIN", "SHAPING"};
            goalType = goalTypes[random.nextInt(goalTypes.length)];
            System.out.println("用户未设置健身目标，随机选择: " + goalType);
        }
        
        advice.setGoalType(goalType);
        
        // 获取用户的饮食偏好
        DietaryPreference preference = dietaryPreferenceRepository.findByUserId(advice.getUserId());
        String adviceContent = "";
        
        // 根据目标类型和饮食偏好设置不同的营养摄入和建议内容
        switch (goalType) {
            case "WEIGHT_LOSS":
                advice.setDailyCalories(1800);
                advice.setProteinIntake(120.0);
                advice.setCarbohydrateIntake(200.0);
                advice.setFatIntake(50.0);
                adviceContent = WEIGHT_LOSS_ADVICES.get(random.nextInt(WEIGHT_LOSS_ADVICES.size()));
                break;
            case "MUSCLE_GAIN":
                advice.setDailyCalories(2500);
                advice.setProteinIntake(150.0);
                advice.setCarbohydrateIntake(300.0);
                advice.setFatIntake(70.0);
                adviceContent = MUSCLE_GAIN_ADVICES.get(random.nextInt(MUSCLE_GAIN_ADVICES.size()));
                break;
            case "SHAPING":
                advice.setDailyCalories(2200);
                advice.setProteinIntake(130.0);
                advice.setCarbohydrateIntake(250.0);
                advice.setFatIntake(60.0);
                adviceContent = SHAPING_ADVICES.get(random.nextInt(SHAPING_ADVICES.size()));
                break;
            default:
                // 默认使用塑形目标
                advice.setGoalType("SHAPING");
                advice.setDailyCalories(2200);
                advice.setProteinIntake(130.0);
                advice.setCarbohydrateIntake(250.0);
                advice.setFatIntake(60.0);
                adviceContent = SHAPING_ADVICES.get(random.nextInt(SHAPING_ADVICES.size()));
                break;
        }
        
        // 根据饮食偏好调整建议内容
        if (preference != null) {
            System.out.println("根据用户饮食偏好调整建议");
            StringBuilder adjustedAdvice = new StringBuilder(adviceContent);
            
            // 添加口味偏好建议
            if (preference.getTastePreference() != null && !preference.getTastePreference().equals("NEUTRAL")) {
                adjustedAdvice.append("\n\n口味偏好调整：");
                switch (preference.getTastePreference()) {
                    case "SWEET":
                        adjustedAdvice.append("您偏好甜食，可以选择水果、蜂蜜等天然甜味食物作为加餐。");
                        break;
                    case "SALTY":
                        adjustedAdvice.append("您偏好咸食，建议控制盐的摄入量，选择低钠盐。");
                        break;
                    case "SOUR":
                        adjustedAdvice.append("您偏好酸味食物，可以适当食用酸奶、柠檬等酸性食物。");
                        break;
                    case "SPICY":
                        adjustedAdvice.append("您偏好辣味食物，可以适量食用辣椒，但注意不要过度刺激肠胃。");
                        break;
                    case "UMAMI":
                        adjustedAdvice.append("您偏好鲜味食物，可以选择香菇、海带等富含鲜味的食物。");
                        break;
                }
            }
            
            // 添加饮食限制建议
            if (preference.getDietaryRestrictions() != null && !preference.getDietaryRestrictions().equals("NONE")) {
                adjustedAdvice.append("\n\n饮食限制调整：");
                switch (preference.getDietaryRestrictions()) {
                    case "VEGAN":
                        adjustedAdvice.append("您是纯素食者，建议增加豆类、坚果、种子等植物蛋白的摄入。");
                        break;
                    case "VEGETARIAN":
                        adjustedAdvice.append("您是素食者，可以通过鸡蛋、牛奶等获取蛋白质。");
                        break;
                    case "PESCATARIAN":
                        adjustedAdvice.append("您是 pescatarian，可以通过鱼类获取优质蛋白质和 omega-3 脂肪酸。");
                        break;
                    case "GLUTEN_FREE":
                        adjustedAdvice.append("您需要无麸质饮食，建议选择大米、玉米、藜麦等无麸质谷物。");
                        break;
                    case "DAIRY_FREE":
                        adjustedAdvice.append("您需要无乳制品饮食，可以选择杏仁奶、椰奶等植物奶替代。");
                        break;
                    case "NUT_FREE":
                        adjustedAdvice.append("您对坚果过敏，建议避免食用坚果及其制品。");
                        break;
                }
            }
            
            // 添加喜爱食物建议
            if (preference.getFavoriteFoods() != null && !preference.getFavoriteFoods().isEmpty()) {
                adjustedAdvice.append("\n\n基于您喜爱的食物：");
                adjustedAdvice.append("可以在饮食计划中适当增加您喜爱的食物，如：").append(preference.getFavoriteFoods());
            }
            
            // 添加不喜欢食物建议
            if (preference.getDislikedFoods() != null && !preference.getDislikedFoods().isEmpty()) {
                adjustedAdvice.append("\n\n避免食物：");
                adjustedAdvice.append("您不喜欢的食物可以用其他替代品替代，如：").append(preference.getDislikedFoods());
            }
            
            // 添加餐频建议
            if (preference.getMealFrequency() != null) {
                adjustedAdvice.append("\n\n餐频建议：");
                adjustedAdvice.append("建议您每天进食").append(preference.getMealFrequency()).append("餐，保持规律的饮食习惯。");
            }
            
            // 添加加餐偏好建议
            if (preference.getSnackPreference() != null) {
                adjustedAdvice.append("\n\n加餐建议：");
                switch (preference.getSnackPreference()) {
                    case "YES":
                        adjustedAdvice.append("您喜欢加餐，可以选择健康的零食，如水果、坚果等。");
                        break;
                    case "NO":
                        adjustedAdvice.append("您不喜欢加餐，建议保持规律的三餐，确保营养摄入充足。");
                        break;
                    case "OCCASIONAL":
                        adjustedAdvice.append("您偶尔加餐，可以在两餐之间适当补充能量。");
                        break;
                }
            }
            
            advice.setAdviceContent(adjustedAdvice.toString());
        } else {
            advice.setAdviceContent(adviceContent);
        }
        
        return dietaryAdviceRepository.save(advice);
    }
    
    // 获取用户饮食建议
    public DietaryAdvice getDietaryAdviceByUserId(Long userId) {
        return dietaryAdviceRepository.findTopByUserIdOrderByCreateTimeDesc(userId);
    }
    
    // 更新饮食建议
    public DietaryAdvice updateDietaryAdvice(DietaryAdvice advice) {
        advice.setUpdateTime(new Date());
        return dietaryAdviceRepository.save(advice);
    }
}