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

    // 获取所有视频
    public List<ExerciseVideo> getAllVideos() {
        return exerciseVideoMapper.selectList(null);
    }

    // 根据ID获取视频
    public ExerciseVideo getVideoById(Long id) {
        return exerciseVideoMapper.selectById(id);
    }

    // 创建视频
    public ExerciseVideo createVideo(ExerciseVideo video) {
        Date now = new Date();
        video.setCreateTime(now);
        video.setUpdateTime(now);
        video.setViewCount(0);
        video.setLikeCount(0);
        exerciseVideoMapper.insert(video);
        return video;
    }

    // 增加视频观看次数
    public void incrementViewCount(Long id) {
        exerciseVideoMapper.incrementViewCount(id, new Date());
    }

    // 增加视频点赞次数
    public void incrementLikeCount(Long id) {
        exerciseVideoMapper.incrementLikeCount(id, new Date());
    }

    // 初始化视频数据
    public void initVideos() {
        // 检查是否已经有视频数据
        List<ExerciseVideo> videos = exerciseVideoMapper.selectList(null);
        if (!videos.isEmpty()) {
            return;
        }

        // 初始化50个不同的动作视频
        String[] difficultyLevels = {"初级", "中级", "高级"};
        String[] targetMusclesList = {
            "胸肌", "背肌", "腿部", "手臂", "肩部", "核心", "全身"
        };

        String[] exerciseNames = {
            "俯卧撑", "深蹲", "卧推", "硬拉", "引体向上", "划船", "肩推",
            "二头弯举", "三头下压", "卷腹", "平板支撑", "臀桥", "箭步蹲",
            "侧平举", "高位下拉", "腿举", "硬拉", "胸推", "腿弯举", "腿屈伸"
        };

        int count = 0;
        for (String exerciseName : exerciseNames) {
            for (String difficultyLevel : difficultyLevels) {
                for (String targetMuscles : targetMusclesList) {
                    if (count >= 50) break;

                    ExerciseVideo video = new ExerciseVideo();
                    video.setExerciseName(exerciseName);
                    video.setVideoTitle(exerciseName + " - " + difficultyLevel + "训练");
                    video.setDescription("这是一个" + difficultyLevel + "级别的" + exerciseName + "训练视频，主要针对" + targetMuscles + "进行训练。");
                    video.setDifficultyLevel(difficultyLevel);
                    video.setTargetMuscles(targetMuscles);
                    video.setDuration(60 + (count % 3) * 30); // 60-120秒
                    video.setViewCount(0);
                    video.setLikeCount(0);
                    video.setVideoUrl("https://vjs.zencdn.net/v/oceans.mp4"); // 设置默认视频URL
                    video.setCreateTime(new Date());
                    video.setUpdateTime(new Date());

                    exerciseVideoMapper.insert(video);
                    count++;
                }
                if (count >= 50) break;
            }
            if (count >= 50) break;
        }
    }
}