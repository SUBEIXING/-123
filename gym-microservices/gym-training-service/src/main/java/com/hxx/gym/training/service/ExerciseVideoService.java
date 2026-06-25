package com.hxx.gym.training.service;

import com.hxx.gym.training.entity.ExerciseVideo;
import com.hxx.gym.training.mapper.ExerciseVideoMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

@Service
public class ExerciseVideoService {

    @Autowired
    private ExerciseVideoMapper exerciseVideoMapper;

    @Autowired
    private FileService fileService;

    public List<ExerciseVideo> getAllVideos() {
        return exerciseVideoMapper.selectList(null);
    }

    public ExerciseVideo getVideoById(Long id) {
        return exerciseVideoMapper.selectById(id);
    }

    public ExerciseVideo createVideo(ExerciseVideo video) {
        Date now = new Date();
        video.setCreateTime(now);
        video.setUpdateTime(now);
        video.setViewCount(0);
        video.setLikeCount(0);
        exerciseVideoMapper.insert(video);
        return video;
    }

    public ExerciseVideo updateVideo(ExerciseVideo video) {
        ExerciseVideo existing = exerciseVideoMapper.selectById(video.getId());
        if (existing == null) {
            throw new RuntimeException("视频不存在");
        }
        video.setUpdateTime(new Date());
        exerciseVideoMapper.updateById(video);
        return exerciseVideoMapper.selectById(video.getId());
    }

    public void deleteVideo(Long id) {
        ExerciseVideo video = exerciseVideoMapper.selectById(id);
        if (video == null) {
            throw new RuntimeException("视频不存在");
        }
        fileService.deleteFile(video.getVideoUrl());
        exerciseVideoMapper.deleteById(id);
    }

    public void incrementViewCount(Long id) {
        exerciseVideoMapper.incrementViewCount(id, new Date());
    }

    public void incrementLikeCount(Long id) {
        exerciseVideoMapper.incrementLikeCount(id, new Date());
    }

    public void initVideos(boolean force) {
        if (force) {
            List<ExerciseVideo> existing = exerciseVideoMapper.selectList(null);
            for (ExerciseVideo v : existing) {
                fileService.deleteFile(v.getVideoUrl());
            }
            exerciseVideoMapper.delete(null);
        } else {
            List<ExerciseVideo> videos = exerciseVideoMapper.selectList(null);
            if (!videos.isEmpty()) {
                return;
            }
        }

        // 训练视频种子数据
        // 使用公开可访问的示例视频，用户可通过上传功能替换为真实训练视频
        String[] sampleVideos = {
            "https://www.w3schools.com/html/mov_bbb.mp4",
            "https://filesamples.com/samples/video/mp4/sample_640x360.mp4",
            "https://test-videos.co.uk/vids/bigbuckbunny/mp4/h264/720/Big_Buck_Bunny_720_10s_1MB.mp4",
            "https://samplelib.com/lib/preview/mp4/sample-5s.mp4",
        };

        Object[][] seedData = {
            // {英文名, 中文动作名, 中文标题, 难度, 目标肌群, 时长, 视频文件名}
            {"Squat (First View)", "深蹲", "深蹲 - 第一视角标准动作", "初级", "腿部", 45, "squat_first_view-220k.mp4"},
            {"Squat (Second View)", "深蹲", "深蹲 - 第二视角侧面示范", "初级", "腿部", 52, "squat_second_view-220k.mp4"},
            {"Squat (Third View)", "深蹲", "深蹲 - 第三视角细节讲解", "中级", "腿部", 48, "squat_third_view-220k.mp4"},
            {"Front Squat Cross Grip", "深蹲", "前蹲 - 交叉握法教学", "中级", "腿部", 58, "front_squat_cross_grip-220k.mp4"},
            {"Front Squat Olympic Grip", "深蹲", "前蹲 - 奥林匹克握法教学", "高级", "腿部", 62, "front_squat_olymipic_grip-220k.mp4"},
            {"Front Squat Using Straps", "深蹲", "前蹲 - 助力带使用技巧", "高级", "腿部", 55, "front_squat_using_straps-220k.mp4"},
            {"Bench Press (First View)", "卧推", "卧推 - 标准动作第一视角", "初级", "胸肌", 50, "bench_press_first_view-220k.mp4"},
            {"Bench Press (Second View)", "卧推", "卧推 - 侧面动作示范", "中级", "胸肌", 48, "bench_press_second_view-220k.mp4"},
            {"Decline Bench Press", "卧推", "下斜卧推 - 下胸部训练", "中级", "胸肌", 42, "decline_bench_press-220k.mp4"},
            {"Incline Bench Press (First View)", "卧推", "上斜卧推 - 上胸部训练第一视角", "中级", "胸肌", 55, "incline_bench_press_first_view-220k.mp4"},
            {"Incline Bench Press (Second View)", "卧推", "上斜卧推 - 侧面动作示范", "中级", "胸肌", 50, "incline_bench_press_second_view-220k.mp4"},
            {"Stiff Legged Deadlift", "硬拉", "直腿硬拉 - 标准动作教学", "中级", "背肌", 60, "stiff_legged_deadlift-220k.mp4"},
            {"Chinup", "引体向上", "引体向上 - 标准动作教学", "中级", "背肌", 38, "chinup-220k.mp4"},
            {"Pullup with Spotter", "引体向上", "引体向上 - 辅助训练方法", "初级", "背肌", 45, "pullup_with_a_spotter-220k.mp4"},
            {"Bent Over Row (First View)", "划船", "俯身划船 - 第一视角动作示范", "初级", "背肌", 55, "bent_over_row_first_view-220k.mp4"},
            {"Bent Over Row (Second View)", "划船", "俯身划船 - 第二视角细节讲解", "中级", "背肌", 52, "bent_over_row_second_view-220k.mp4"},
            {"Seated Row Various Grips", "划船", "坐姿划船 - 多种握法教学", "初级", "背肌", 65, "seated_row_various_grips-220k.mp4"},
            {"Long Row (First View)", "划船", "长距划船 - 第一视角标准动作", "中级", "背肌", 48, "long_row_first_view-220k.mp4"},
            {"Long Row (Second View)", "划船", "长距划船 - 握法与附件详解", "中级", "背肌", 58, "long_row_alternate_attachment_and_grip-220k.mp4"},
            {"Bicep Curl (Machine)", "二头弯举", "二头弯举 - 器械训练教学", "初级", "手臂", 35, "bicep_curl_icarian_selectorized_machine-220k.mp4"},
            {"Dumbbell Bicep Curl", "二头弯举", "哑铃二头弯举 - 自由重量训练", "初级", "手臂", 42, "dumbbell_bicep_curl-220k.mp4"},
            {"Tricep Pushdown", "三头下压", "三头下压 - 绳索下压标准动作", "初级", "手臂", 38, "tricep_pushdown-220k.mp4"},
            {"Dumbbell Tricep Skullcrasher", "三头下压", "哑铃三头碎颅者 - 肱三头肌训练", "中级", "手臂", 45, "dumbbell_tricep_skullcrasher-220k.mp4"},
            {"Lateral Raise (Machine)", "侧平举", "侧平举 - 器械训练教学", "初级", "肩部", 40, "lateral_raise-220k.mp4"},
            {"Dumbbell Lateral Raise", "侧平举", "哑铃侧平举 - 三角肌中束训练", "初级", "肩部", 35, "dumbbell_lateral_raise-220k.mp4"},
            {"Shoulder Press / Upright Row", "肩推", "直立划船 - 肩部训练教学", "中级", "肩部", 42, "upright_row-220k.mp4"},
            {"Pulldown (Hammer Strength)", "高位下拉", "高位下拉 - 悍马机训练教学", "初级", "背肌", 48, "pulldown_hammer_strength_machine-220k.mp4"},
            {"Pulldown (Icarian)", "高位下拉", "高位下拉 - 器械训练教学", "初级", "背肌", 50, "pulldown_icarian_selectorized_machine-220k.mp4"},
            {"Lunge (First View)", "箭步蹲", "箭步蹲 - 第一视角标准动作", "初级", "腿部", 38, "lunge_first_view-220k.mp4"},
            {"Lunge (Second View)", "箭步蹲", "箭步蹲 - 第二视角侧面示范", "初级", "腿部", 42, "lunge_second_view-220k.mp4"},
            {"Leg Press", "腿举", "腿举 - 倒蹬机标准动作", "初级", "腿部", 45, "leg_press-220k.mp4"},
            {"Leg Extension", "腿屈伸", "腿屈伸 - 股四头肌训练", "初级", "腿部", 35, "leg_extension-220k.mp4"},
            {"Leg Curl", "腿弯举", "腿弯举 - 腘绳肌训练教学", "初级", "腿部", 38, "leg_curl-220k.mp4"},
            {"Standing Calf Raise", "站姿提踵", "站姿提踵 - 小腿肌肉训练", "初级", "腿部", 32, "standing_calf_raise-220k.mp4"},
            {"Standing Calf Raise Foot View", "站姿提踵", "站姿提踵 - 脚部细节特写", "初级", "腿部", 30, "standing_calf_raise_foot_view-220k.mp4"},
            {"Seated Calf Raise (First View)", "坐姿提踵", "坐姿提踵 - 第一视角标准动作", "初级", "腿部", 35, "seated_calf_raise_first_view-220k.mp4"},
            {"Seated Calf Raise (Second View)", "坐姿提踵", "坐姿提踵 - 第二视角动作示范", "初级", "腿部", 32, "seated_calf_raise_second_view-220k.mp4"},
            {"Leg Press Machine Calf Raise", "坐姿提踵", "倒蹬机提踵 - 小腿训练变式", "中级", "腿部", 30, "leg_press_machine_calf_raise-220k.mp4"},
            {"Cable Crossover", "绳索飞鸟", "绳索飞鸟 - 胸肌中缝训练", "中级", "胸肌", 50, "cable_crossover-220k.mp4"},
            {"Chest Flies", "蝴蝶机夹胸", "蝴蝶机夹胸 - 胸肌塑形训练", "初级", "胸肌", 40, "chest_flies-220k.mp4"},
            {"Incline Bench Press Seat Adjustment", "卧推", "上斜卧推 - 座椅调整技巧", "初级", "胸肌", 28, "incline_bench_press_seat_adjustment-220k.mp4"},
            {"Long Row (Second View)", "划船", "长距划船 - 第二视角训练教学", "高级", "背肌", 52, "long_row_second_view-220k.mp4"},
        };

        int idx = 0;
        for (Object[] data : seedData) {
            ExerciseVideo video = new ExerciseVideo();
            video.setExerciseName((String) data[1]);
            video.setVideoTitle((String) data[2]);
            video.setDescription(((String) data[1]) + "标准动作演示 - 可通过上传功能替换为真实训练视频");
            video.setDifficultyLevel((String) data[3]);
            video.setTargetMuscles((String) data[4]);
            video.setDuration((int) data[5]);
            video.setViewCount(0);
            video.setLikeCount(0);
            video.setVideoUrl(sampleVideos[idx % sampleVideos.length]);
            video.setCreateTime(new Date());
            video.setUpdateTime(new Date());
            exerciseVideoMapper.insert(video);
            idx++;
        }
    }
}