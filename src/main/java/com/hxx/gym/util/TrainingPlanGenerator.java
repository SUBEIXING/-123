package com.hxx.gym.util;

import com.hxx.gym.entity.BodyData;
import com.hxx.gym.entity.FitnessGoal;
import com.hxx.gym.entity.TrainingPlan;
import com.hxx.gym.entity.TrainingPlanDetail;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class TrainingPlanGenerator {
    
    // 生成个性化训练计划
    public static TrainingPlan generatePlan(BodyData bodyData, FitnessGoal fitnessGoal) {
        TrainingPlan plan = new TrainingPlan();
        plan.setUserId(bodyData.getUserId());
        plan.setCreateTime(new Date());
        plan.setUpdateTime(new Date());
        plan.setStatus("ACTIVE");
        
        // 生成唯一的计划名称
        String timestamp = String.valueOf(System.currentTimeMillis());
        
        // 格式化生成时间
        java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        String generateTime = sdf.format(new Date());
        
        // 根据健身目标设置计划名称和周数
        String goalType = fitnessGoal.getGoalType();
        String planDescription = "根据用户情况自动生成的个性化训练计划(生成时间: " + generateTime + ")";
        
        if (goalType.equals("WEIGHT_LOSS")) {
            plan.setPlanName("减肥塑形计划_" + timestamp);
            plan.setWeekCount(12);
        } else if (goalType.equals("MUSCLE_GAIN")) {
            plan.setPlanName("增肌训练计划_" + timestamp);
            plan.setWeekCount(16);
        } else if (goalType.equals("SHAPING")) {
            plan.setPlanName("体型塑造计划_" + timestamp);
            plan.setWeekCount(8);
        } else {
            plan.setPlanName("个性化训练计划_" + timestamp);
            plan.setWeekCount(10);
        }
        
        // 确保设置计划描述，包含生成时间
        plan.setPlanDescription(planDescription);
        
        return plan;
    }
    
    // 生成训练计划详情
    public static List<TrainingPlanDetail> generatePlanDetails(Long planId, BodyData bodyData, FitnessGoal fitnessGoal) {
        List<TrainingPlanDetail> details = new ArrayList<>();
        String goalType = fitnessGoal.getGoalType();
        
        // 计算BMI和训练强度
        double bmi = calculateBMI(bodyData.getHeight(), bodyData.getWeight());
        String intensity = getTrainingIntensity(bmi, goalType);
        
        // 为每周的每一天生成训练内容
        for (int day = 1; day <= 7; day++) {
            // 生成主要训练项目
            TrainingPlanDetail mainDetail = new TrainingPlanDetail();
            mainDetail.setPlanId(planId);
            mainDetail.setDayOfWeek(day);
            mainDetail.setCreateTime(new Date());
            mainDetail.setUpdateTime(new Date());
            mainDetail.setIsCompleted(false);
            
            // 根据不同目标类型和星期几生成训练内容
            String exerciseContent = generateExerciseContent(day, goalType, intensity);
            mainDetail.setExerciseContent(exerciseContent);
            
            // 设置预计时长
            int duration = getDurationByIntensity(intensity);
            mainDetail.setDuration(duration);
            
            // 设置训练类型
            if (day == 3 || day == 7) {
                mainDetail.setExerciseType("休息日");
                mainDetail.setDifficulty("初级");
            } else if (day == 6) {
                mainDetail.setExerciseType("高强度间歇训练");
                mainDetail.setDifficulty("高级");
            } else if (goalType.equals("WEIGHT_LOSS")) {
                mainDetail.setExerciseType("有氧+力量训练");
                mainDetail.setDifficulty("中级");
            } else if (goalType.equals("MUSCLE_GAIN")) {
                mainDetail.setExerciseType("力量训练");
                mainDetail.setDifficulty("高级");
            } else {
                mainDetail.setExerciseType("综合训练");
                mainDetail.setDifficulty("中级");
            }
            
            // 设置其他属性
            mainDetail.setSets(3); // 默认组数
            mainDetail.setReps(12); // 默认次数
            mainDetail.setRestTime(60); // 默认休息时间（秒）
            
            // 生成今天主要训练内容
            String todayMainExercise = generateTodayMainExercise(day, goalType);
            mainDetail.setTodayMainExercise(todayMainExercise);
            
            // 估算消耗的热量
            double caloriesBurned = estimateCaloriesBurned(bodyData, duration, intensity, mainDetail.getExerciseType());
            mainDetail.setCaloriesBurned(caloriesBurned);
            
            // 添加备注
            if (intensity.equals("HIGH")) {
                mainDetail.setNotes("高强度训练，注意动作规范，避免受伤");
            } else if (intensity.equals("LOW")) {
                mainDetail.setNotes("低强度训练，循序渐进，逐渐增加训练量");
            } else {
                mainDetail.setNotes("中等强度训练，保持良好的训练节奏");
            }
            
            details.add(mainDetail);
        }
        
        return details;
    }
    
    // 生成今天主要训练内容
    private static String generateTodayMainExercise(int day, String goalType) {
        switch (day) {
            case 1: // 周一
                if (goalType.equals("WEIGHT_LOSS")) {
                    return "有氧运动（跑步机）+ 下肢力量训练（深蹲）";
                } else if (goalType.equals("MUSCLE_GAIN")) {
                    return "胸部和背部训练（卧推、硬拉）";
                } else {
                    return "肩部训练（哑铃飞鸟、侧平举）";
                }
            case 2: // 周二
                if (goalType.equals("WEIGHT_LOSS")) {
                    return "有氧运动（椭圆机）+ 核心训练（仰卧起坐）";
                } else if (goalType.equals("MUSCLE_GAIN")) {
                    return "腿部训练（深蹲、腿举）";
                } else {
                    return "核心训练（平板支撑、卷腹）";
                }
            case 3: // 周三
                return "休息日，建议进行轻度拉伸或瑜伽";
            case 4: // 周四
                if (goalType.equals("WEIGHT_LOSS")) {
                    return "有氧运动（动感单车）+ 上肢力量训练（哑铃肩推）";
                } else if (goalType.equals("MUSCLE_GAIN")) {
                    return "肩部训练（肩推、侧平举）";
                } else {
                    return "手臂训练（哑铃弯举、三头下压）";
                }
            case 5: // 周五
                if (goalType.equals("WEIGHT_LOSS")) {
                    return "有氧运动（游泳）+ 核心训练（平板支撑）";
                } else if (goalType.equals("MUSCLE_GAIN")) {
                    return "背部训练（引体向上、高位下拉）";
                } else {
                    return "臀部训练（臀桥）+ 核心训练（侧平板支撑）";
                }
            case 6: // 周六
                return "高强度间歇训练(HIIT)";
            case 7: // 周日
                return "休息日，建议充分休息，补充营养";
            default:
                return "综合训练";
        }
    }
    
    // 估算消耗的热量（千卡）
    private static double estimateCaloriesBurned(BodyData bodyData, int duration, String intensity, String exerciseType) {
        // 基础代谢率（BMR）
        double bmr = 0;
        // 简化的BMR计算公式（哈里斯-本尼迪克特方程）
        if (bodyData.getBasalMetabolicRate() != null && bodyData.getBasalMetabolicRate() > 0) {
            bmr = bodyData.getBasalMetabolicRate();
        } else {
            // 如果没有提供基础代谢率，使用简化公式估算
            double weight = bodyData.getWeight() != null ? bodyData.getWeight() : 70.0;
            // 简化公式：BMR = 体重(kg) * 22
            bmr = weight * 22;
        }
        
        // 活动强度系数
        double intensityFactor = 0;
        switch (intensity) {
            case "HIGH":
                intensityFactor = 0.015; // 高强度训练
                break;
            case "MEDIUM":
                intensityFactor = 0.010; // 中等强度训练
                break;
            case "LOW":
                intensityFactor = 0.008; // 低强度训练
                break;
            default:
                intensityFactor = 0.010;
        }
        
        // 训练类型系数
        double exerciseFactor = 1.0;
        if (exerciseType.equals("高强度间歇训练")) {
            exerciseFactor = 1.5;
        } else if (exerciseType.equals("有氧+力量训练")) {
            exerciseFactor = 1.2;
        } else if (exerciseType.equals("力量训练")) {
            exerciseFactor = 1.1;
        } else if (exerciseType.equals("综合训练")) {
            exerciseFactor = 1.0;
        } else if (exerciseType.equals("休息日")) {
            exerciseFactor = 0.3;
        }
        
        // 计算消耗的热量
        double caloriesBurned = bmr * intensityFactor * duration * exerciseFactor;
        
        // 四舍五入到整数
        return Math.round(caloriesBurned);
    }
    
    // 计算BMI
    private static double calculateBMI(Double height, Double weight) {
        // BMI = 体重(kg) / 身高(m)^2
        if (height == null || weight == null || height <= 0 || weight <= 0) {
            return 22.0; // 默认BMI值
        }
        double heightInMeters = height / 100;
        return weight / (heightInMeters * heightInMeters);
    }
    
    // 根据BMI和目标类型获取训练强度
    private static String getTrainingIntensity(double bmi, String goalType) {
        if (goalType.equals("WEIGHT_LOSS")) {
            if (bmi > 30) {
                return "LOW"; // 肥胖人群，从低强度开始
            } else if (bmi > 25) {
                return "MEDIUM"; // 超重人群，中等强度
            } else {
                return "HIGH"; // 正常体重，高强度
            }
        } else if (goalType.equals("MUSCLE_GAIN")) {
            if (bmi < 18.5) {
                return "LOW"; // 偏瘦人群，从低强度开始
            } else if (bmi < 24) {
                return "MEDIUM"; // 正常体重，中等强度
            } else {
                return "HIGH"; // 超重人群，高强度
            }
        } else { // SHAPING
            return "MEDIUM"; // 塑形目标，中等强度
        }
    }
    
    // 根据强度获取训练时长
    private static int getDurationByIntensity(String intensity) {
        switch (intensity) {
            case "LOW":
                return 30;
            case "MEDIUM":
                return 45;
            case "HIGH":
                return 60;
            default:
                return 45;
        }
    }
    
    // 生成每日训练内容
    private static String generateExerciseContent(int day, String goalType, String intensity) {
        StringBuilder content = new StringBuilder();
        
        // 根据星期几和目标类型生成不同的训练内容
        switch (day) {
            case 1: // 周一
                if (goalType.equals("WEIGHT_LOSS")) {
                    content.append("1. 热身：动态拉伸 10分钟\n");
                    content.append("2. 有氧运动：跑步机 (30分钟，速度6-8km/h)\n");
                    content.append("3. 力量训练：深蹲 (2组 x 15次，重量20kg)\n");
                    content.append("4. 力量训练：俯卧撑 (2组 x 10次)\n");
                    content.append("5. 力量训练：平板支撑 (2组 x 45秒)\n");
                    content.append("6. 冷却：静态拉伸 10分钟\n");
                } else if (goalType.equals("MUSCLE_GAIN")) {
                    content.append("1. 热身：动态拉伸 10分钟\n");
                    content.append("2. 力量训练：卧推 (3组 x 12次，重量40kg)\n");
                    content.append("3. 力量训练：硬拉 (3组 x 10次，重量60kg)\n");
                    content.append("4. 力量训练：划船 (3组 x 12次，重量30kg)\n");
                    content.append("5. 力量训练：二头弯举 (3组 x 12次，重量15kg)\n");
                    content.append("6. 冷却：静态拉伸 10分钟\n");
                } else {
                    content.append("1. 热身：动态拉伸 10分钟\n");
                    content.append("2. 力量训练：哑铃飞鸟 (3组 x 15次，重量10kg)\n");
                    content.append("3. 力量训练：侧平举 (3组 x 12次，重量8kg)\n");
                    content.append("4. 力量训练：前平举 (3组 x 12次，重量8kg)\n");
                    content.append("5. 有氧运动：椭圆机 (20分钟，阻力5-7)\n");
                    content.append("6. 冷却：静态拉伸 10分钟\n");
                }
                break;
            case 2: // 周二
                if (goalType.equals("WEIGHT_LOSS")) {
                    content.append("1. 热身：动态拉伸 10分钟\n");
                    content.append("2. 有氧运动：椭圆机 (30分钟，阻力6-8)\n");
                    content.append("3. 力量训练：弓步 (2组 x 15次/腿，重量10kg)\n");
                    content.append("4. 力量训练：仰卧起坐 (2组 x 20次)\n");
                    content.append("5. 力量训练：俄罗斯转体 (2组 x 20次，重量5kg)\n");
                    content.append("6. 冷却：静态拉伸 10分钟\n");
                } else if (goalType.equals("MUSCLE_GAIN")) {
                    content.append("1. 热身：动态拉伸 10分钟\n");
                    content.append("2. 力量训练：深蹲 (4组 x 8次，重量80kg)\n");
                    content.append("3. 力量训练：腿举 (3组 x 10次，重量120kg)\n");
                    content.append("4. 力量训练：腿弯举 (3组 x 12次，重量40kg)\n");
                    content.append("5. 力量训练：小腿提踵 (4组 x 15次，重量30kg)\n");
                    content.append("6. 冷却：静态拉伸 10分钟\n");
                } else {
                    content.append("1. 热身：动态拉伸 10分钟\n");
                    content.append("2. 力量训练：平板支撑 (3组 x 60秒)\n");
                    content.append("3. 力量训练：卷腹 (3组 x 20次)\n");
                    content.append("4. 力量训练：反向卷腹 (3组 x 15次)\n");
                    content.append("5. 有氧运动：跳绳 (15分钟，120次/分钟)\n");
                    content.append("6. 冷却：静态拉伸 10分钟\n");
                }
                break;
            case 3: // 周三
                content.append("1. 休息日\n");
                content.append("2. 建议：进行轻度拉伸或瑜伽 30分钟\n");
                content.append("3. 建议：保持充足的水分摄入\n");
                content.append("4. 建议：保证7-8小时的睡眠\n");
                break;
            case 4: // 周四
                if (goalType.equals("WEIGHT_LOSS")) {
                    content.append("1. 热身：动态拉伸 10分钟\n");
                    content.append("2. 有氧运动：动感单车 (30分钟，中等强度)\n");
                    content.append("3. 力量训练：哑铃肩推 (2组 x 12次，重量10kg)\n");
                    content.append("4. 力量训练：俯身划船 (2组 x 10次，重量15kg)\n");
                    content.append("5. 力量训练：侧平板支撑 (2组 x 45秒/侧)\n");
                    content.append("6. 冷却：静态拉伸 10分钟\n");
                } else if (goalType.equals("MUSCLE_GAIN")) {
                    content.append("1. 热身：动态拉伸 10分钟\n");
                    content.append("2. 力量训练：肩推 (4组 x 8次，重量30kg)\n");
                    content.append("3. 力量训练：侧平举 (3组 x 12次，重量10kg)\n");
                    content.append("4. 力量训练：俯身飞鸟 (3组 x 15次，重量8kg)\n");
                    content.append("5. 力量训练：面拉 (3组 x 12次，重量15kg)\n");
                    content.append("6. 冷却：静态拉伸 10分钟\n");
                } else {
                    content.append("1. 热身：动态拉伸 10分钟\n");
                    content.append("2. 力量训练：哑铃弯举 (3组 x 15次，重量10kg)\n");
                    content.append("3. 力量训练：三头下压 (3组 x 12次，重量20kg)\n");
                    content.append("4. 力量训练：锤式弯举 (3组 x 12次，重量8kg)\n");
                    content.append("5. 有氧运动：游泳 (20分钟，自由泳)\n");
                    content.append("6. 冷却：静态拉伸 10分钟\n");
                }
                break;
            case 5: // 周五
                if (goalType.equals("WEIGHT_LOSS")) {
                    content.append("1. 热身：动态拉伸 10分钟\n");
                    content.append("2. 有氧运动：游泳 (30分钟，混合泳姿)\n");
                    content.append("3. 力量训练：平板支撑 (2组 x 45秒)\n");
                    content.append("4. 力量训练：俄罗斯转体 (2组 x 20次，重量5kg)\n");
                    content.append("5. 力量训练：臀桥 (2组 x 15次，重量20kg)\n");
                    content.append("6. 冷却：静态拉伸 10分钟\n");
                } else if (goalType.equals("MUSCLE_GAIN")) {
                    content.append("1. 热身：动态拉伸 10分钟\n");
                    content.append("2. 力量训练：引体向上 (4组 x 8次)\n");
                    content.append("3. 力量训练：高位下拉 (3组 x 10次，重量50kg)\n");
                    content.append("4. 力量训练：坐姿划船 (3组 x 12次，重量40kg)\n");
                    content.append("5. 力量训练：单臂哑铃划船 (3组 x 12次/侧，重量20kg)\n");
                    content.append("6. 冷却：静态拉伸 10分钟\n");
                } else {
                    content.append("1. 热身：动态拉伸 10分钟\n");
                    content.append("2. 力量训练：臀桥 (3组 x 15次，重量25kg)\n");
                    content.append("3. 力量训练：侧平板支撑 (3组 x 45秒/侧)\n");
                    content.append("4. 力量训练：大腿内侧拉伸 (3组 x 30秒/侧)\n");
                    content.append("5. 有氧运动：快走 (20分钟，速度6km/h)\n");
                    content.append("6. 冷却：静态拉伸 10分钟\n");
                }
                break;
            case 6: // 周六
                content.append("1. 热身：动态拉伸 10分钟\n");
                content.append("2. 高强度间歇训练(HIIT)：20分钟\n");
                content.append("   - 1分钟冲刺+2分钟慢跑，重复5次\n");
                content.append("   - 30秒深蹲跳+30秒休息，重复4次\n");
                content.append("   - 30秒俯卧撑+30秒休息，重复4次\n");
                content.append("3. 核心训练：平板支撑 (3组 x 60秒)\n");
                content.append("4. 冷却：静态拉伸 15分钟\n");
                break;
            case 7: // 周日
                content.append("1. 休息日\n");
                content.append("2. 建议：充分休息，补充营养\n");
                content.append("3. 建议：进行轻度活动，如散步或瑜伽\n");
                content.append("4. 建议：制定下周训练计划\n");
                break;
        }
        
        return content.toString();
    }
}