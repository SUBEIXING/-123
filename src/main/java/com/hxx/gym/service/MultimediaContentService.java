package com.hxx.gym.service;

import com.hxx.gym.entity.ExerciseVideo;
import com.hxx.gym.entity.TrainingLog;
import com.hxx.gym.repository.ExerciseVideoRepository;
import com.hxx.gym.repository.TrainingLogRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

@Service
public class MultimediaContentService {
    
    @Autowired
    private ExerciseVideoRepository exerciseVideoRepository;
    
    @Autowired
    private TrainingLogRepository trainingLogRepository;
    
    // 初始化动作视频数据
    public void initExerciseVideos() {
        // 检查是否已有视频数据
        if (exerciseVideoRepository.count() > 0) {
            return;
        }
        
        // 创建示例动作视频
        createExerciseVideo(
                "深蹲",
                "标准深蹲动作教程",
                "详细讲解深蹲的正确姿势和技巧，帮助你避免受伤并获得最佳训练效果。",
                "https://example.com/videos/squat.mp4",
                300,
                "初级",
                "腿部、臀部",
                "https://example.com/images/squat.jpg"
        );
        
        createExerciseVideo(
                "卧推",
                "平板卧推动作教程",
                "详细讲解平板卧推的正确姿势和技巧，帮助你安全有效地训练胸肌。",
                "https://example.com/videos/bench-press.mp4",
                360,
                "中级",
                "胸部、肩部、肱三头肌",
                "https://example.com/images/bench-press.jpg"
        );
        
        createExerciseVideo(
                "硬拉",
                "罗马尼亚硬拉动作教程",
                "详细讲解罗马尼亚硬拉的正确姿势和技巧，帮助你训练背部和腿部后侧肌群。",
                "https://example.com/videos/deadlift.mp4",
                420,
                "高级",
                "背部、腿部后侧",
                "https://example.com/images/deadlift.jpg"
        );
        
        createExerciseVideo(
                "引体向上",
                "标准引体向上动作教程",
                "详细讲解引体向上的正确姿势和技巧，帮助你训练背部和肱二头肌。",
                "https://example.com/videos/pull-up.mp4",
                240,
                "中级",
                "背部、肱二头肌",
                "https://example.com/images/pull-up.jpg"
        );
        
        createExerciseVideo(
                "俯卧撑",
                "标准俯卧撑动作教程",
                "详细讲解俯卧撑的正确姿势和技巧，帮助你训练胸部、肩部和肱三头肌。",
                "https://example.com/videos/push-up.mp4",
                180,
                "初级",
                "胸部、肩部、肱三头肌",
                "https://example.com/images/push-up.jpg"
        );
    }
    
    // 创建动作视频
    private void createExerciseVideo(String exerciseName, String videoTitle, String description, String videoUrl, 
                                   Integer duration, String difficultyLevel, String targetMuscles, String coverImageUrl) {
        ExerciseVideo video = new ExerciseVideo();
        video.setExerciseName(exerciseName);
        video.setVideoTitle(videoTitle);
        video.setDescription(description);
        video.setVideoUrl(videoUrl);
        video.setDuration(duration);
        video.setDifficultyLevel(difficultyLevel);
        video.setTargetMuscles(targetMuscles);
        video.setCoverImageUrl(coverImageUrl);
        video.setViewCount(0);
        video.setLikeCount(0);
        video.setCreateTime(new Date());
        video.setUpdateTime(new Date());
        exerciseVideoRepository.save(video);
    }
    
    // 获取所有动作视频
    public List<ExerciseVideo> getAllExerciseVideos() {
        return exerciseVideoRepository.findAll();
    }
    
    // 根据ID获取动作视频
    public ExerciseVideo getExerciseVideoById(Long id) {
        return exerciseVideoRepository.findById(id).orElse(null);
    }
    
    // 根据动作名称获取视频
    public List<ExerciseVideo> getExerciseVideosByExerciseName(String exerciseName) {
        return exerciseVideoRepository.findByExerciseName(exerciseName);
    }
    
    // 根据难度等级获取视频
    public List<ExerciseVideo> getExerciseVideosByDifficultyLevel(String difficultyLevel) {
        return exerciseVideoRepository.findByDifficultyLevel(difficultyLevel);
    }
    
    // 根据目标肌群获取视频
    public List<ExerciseVideo> getExerciseVideosByTargetMuscles(String targetMuscles) {
        return exerciseVideoRepository.findByTargetMuscles(targetMuscles);
    }
    
    // 获取热门视频（按观看次数排序）
    public List<ExerciseVideo> getPopularVideos() {
        return exerciseVideoRepository.findAllByOrderByViewCountDesc();
    }
    
    // 获取点赞最多的视频
    public List<ExerciseVideo> getMostLikedVideos() {
        return exerciseVideoRepository.findAllByOrderByLikeCountDesc();
    }
    
    // 增加视频观看次数
    public void incrementViewCount(Long videoId) {
        ExerciseVideo video = exerciseVideoRepository.findById(videoId).orElse(null);
        if (video != null) {
            video.setViewCount(video.getViewCount() + 1);
            video.setUpdateTime(new Date());
            exerciseVideoRepository.save(video);
        }
    }
    
    // 增加视频点赞次数
    public void incrementLikeCount(Long videoId) {
        ExerciseVideo video = exerciseVideoRepository.findById(videoId).orElse(null);
        if (video != null) {
            video.setLikeCount(video.getLikeCount() + 1);
            video.setUpdateTime(new Date());
            exerciseVideoRepository.save(video);
        }
    }
    
    // 创建训练日志
    public TrainingLog createTrainingLog(TrainingLog log) {
        log.setCreateTime(new Date());
        log.setUpdateTime(new Date());
        return trainingLogRepository.save(log);
    }
    
    // 获取用户的训练日志
    public List<TrainingLog> getTrainingLogsByUserId(Long userId) {
        return trainingLogRepository.findByUserIdOrderByTrainingDateDesc(userId);
    }
    
    // 根据计划ID获取训练日志
    public List<TrainingLog> getTrainingLogsByPlanId(Long planId) {
        return trainingLogRepository.findByPlanIdOrderByTrainingDateDesc(planId);
    }
    
    // 根据用户ID和日期范围获取训练日志
    public List<TrainingLog> getTrainingLogsByUserIdAndDateRange(
            Long userId, Date startDate, Date endDate) {
        return trainingLogRepository.findByUserIdAndTrainingDateBetweenOrderByTrainingDateDesc(
                userId, startDate, endDate);
    }
    
    // 获取用户已分享的训练日志
    public List<TrainingLog> getSharedTrainingLogsByUserId(Long userId) {
        return trainingLogRepository.findByUserIdAndShareStatusOrderByTrainingDateDesc(
                userId, "shared");
    }
    
    // 更新训练日志
    public TrainingLog updateTrainingLog(TrainingLog log) {
        log.setUpdateTime(new Date());
        return trainingLogRepository.save(log);
    }
    
    // 删除训练日志
    public void deleteTrainingLog(Long id) {
        trainingLogRepository.deleteById(id);
    }
    
    // 分享训练日志
    public TrainingLog shareTrainingLog(Long id) {
        TrainingLog log = trainingLogRepository.findById(id).orElse(null);
        if (log != null) {
            log.setShareStatus("shared");
            log.setUpdateTime(new Date());
            return trainingLogRepository.save(log);
        }
        return null;
    }
}