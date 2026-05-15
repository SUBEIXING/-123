package com.hxx.gym.util;

import com.hxx.gym.entity.Exercise;
import com.hxx.gym.repository.ExerciseRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * 健身动作数据生成器
 * 用于生成模拟的健身动作数据，以便测试和演示
 */
@Component
public class ExerciseDataGenerator {
    
    @Autowired
    private ExerciseRepository exerciseRepository;
    
    // 不同肌肉群的动作列表
    private static final List<String> CHEST_EXERCISES = List.of(
        "俯卧撑", "哑铃卧推", "杠铃卧推", "双杠臂屈伸", "蝴蝶机夹胸", "坐姿推胸", "上斜卧推", "下斜卧推", "哑铃飞鸟", "绳索夹胸"
    );
    
    private static final List<String> BACK_EXERCISES = List.of(
        "引体向上", "高位下拉", "硬拉", "杠铃划船", "哑铃划船", "坐姿划船", "单臂哑铃划船", "杠铃耸肩", "高位下拉", "T杠划船"
    );
    
    private static final List<String> SHOULDERS_EXERCISES = List.of(
        "哑铃侧平举", "哑铃前平举", "哑铃肩推", "杠铃肩推", "俯身飞鸟", "绳索侧平举", "器械肩推", "面拉", "哑铃环绕", "坐姿哑铃肩推"
    );
    
    private static final List<String> ARMS_EXERCISES = List.of(
        "杠铃弯举", "哑铃弯举", "锤式弯举", "绳索弯举", "三头肌下压", "哑铃三头肌伸展", "杠铃三头肌伸展", "窄距卧推", "仰卧臂屈伸", "双杠臂屈伸"
    );
    
    private static final List<String> LEGS_EXERCISES = List.of(
        "深蹲", "硬拉", "腿举", "箭步蹲", "罗马尼亚硬拉", "腿弯举", "腿屈伸", "提踵", "坐姿腿屈伸", "哑铃箭步蹲"
    );
    
    private static final List<String> CORE_EXERCISES = List.of(
        "平板支撑", "卷腹", "仰卧起坐", "俄罗斯转体", "悬垂举腿", "侧平板支撑", "反向卷腹", "V字支撑", "坐姿收腿", "登山跑"
    );
    
    private static final List<String> FULL_BODY_EXERCISES = List.of(
        "波比跳", "开合跳", "登山跑", "高抬腿", "跳绳", "深蹲跳", "俯卧撑击掌", "跳远", "短跑", "游泳"
    );
    
    // 难度级别
    private static final List<String> DIFFICULTY_LEVELS = List.of("BEGINNER", "INTERMEDIATE", "ADVANCED");
    
    /**
     * 生成并保存健身动作数据
     */
    public void generateExerciseData() {
        List<Exercise> exercises = new ArrayList<>();
        
        // 生成胸部动作
        generateExercisesForMuscleGroup(exercises, "CHEST", CHEST_EXERCISES);
        
        // 生成背部动作
        generateExercisesForMuscleGroup(exercises, "BACK", BACK_EXERCISES);
        
        // 生成肩部动作
        generateExercisesForMuscleGroup(exercises, "SHOULDERS", SHOULDERS_EXERCISES);
        
        // 生成手臂动作
        generateExercisesForMuscleGroup(exercises, "ARMS", ARMS_EXERCISES);
        
        // 生成腿部动作
        generateExercisesForMuscleGroup(exercises, "LEGS", LEGS_EXERCISES);
        
        // 生成核心动作
        generateExercisesForMuscleGroup(exercises, "CORE", CORE_EXERCISES);
        
        // 生成全身动作
        generateExercisesForMuscleGroup(exercises, "FULL_BODY", FULL_BODY_EXERCISES);
        
        // 保存到数据库
        exerciseRepository.saveAll(exercises);
        System.out.println("生成了 " + exercises.size() + " 个健身动作");
    }
    
    /**
     * 为指定肌肉群生成动作
     * @param exercises 动作列表
     * @param muscleGroup 肌肉群
     * @param exerciseNames 动作名称列表
     */
    private void generateExercisesForMuscleGroup(List<Exercise> exercises, String muscleGroup, List<String> exerciseNames) {
        for (int i = 0; i < exerciseNames.size(); i++) {
            Exercise exercise = new Exercise();
            exercise.setName(exerciseNames.get(i));
            exercise.setDescription(generateDescription(exerciseNames.get(i), muscleGroup));
            exercise.setMuscleGroup(muscleGroup);
            exercise.setDifficulty(DIFFICULTY_LEVELS.get(i % DIFFICULTY_LEVELS.size()));
            exercise.setVideoUrl("https://example.com/exercise-videos/" + exerciseNames.get(i).replace(" ", "-") + ".mp4");
            exercise.setCreateTime(new Date());
            exercises.add(exercise);
        }
    }
    
    /**
     * 生成动作描述
     * @param name 动作名称
     * @param muscleGroup 肌肉群
     * @return 动作描述
     */
    private String generateDescription(String name, String muscleGroup) {
        return String.format("%s是一种针对%s的有效训练动作，可以帮助增强肌肉力量和耐力。建议在专业指导下进行训练，注意保持正确的姿势，避免受伤。", 
            name, getMuscleGroupName(muscleGroup));
    }
    
    /**
     * 获取肌肉群中文名称
     * @param muscleGroup 肌肉群英文名称
     * @return 肌肉群中文名称
     */
    private String getMuscleGroupName(String muscleGroup) {
        switch (muscleGroup) {
            case "CHEST":
                return "胸部";
            case "BACK":
                return "背部";
            case "SHOULDERS":
                return "肩部";
            case "ARMS":
                return "手臂";
            case "LEGS":
                return "腿部";
            case "CORE":
                return "核心";
            case "FULL_BODY":
                return "全身";
            default:
                return muscleGroup;
        }
    }
}