package com.hxx.gym.controller;

import com.hxx.gym.entity.ExerciseVideo;
import com.hxx.gym.entity.TrainingLog;
import com.hxx.gym.service.MultimediaContentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Date;

@RestController
@RequestMapping("/api/multimedia")
public class MultimediaContentController {
    
    @Autowired
    private MultimediaContentService multimediaContentService;
    
    // 初始化动作视频数据
    @PostMapping("/videos/init")
    public ResponseEntity<?> initExerciseVideos() {
        multimediaContentService.initExerciseVideos();
        return ResponseEntity.ok().build();
    }
    
    // 获取所有动作视频
    @GetMapping("/videos")
    public ResponseEntity<List<ExerciseVideo>> getAllExerciseVideos() {
        List<ExerciseVideo> videos = multimediaContentService.getAllExerciseVideos();
        return ResponseEntity.ok(videos);
    }
    
    // 根据ID获取动作视频
    @GetMapping("/videos/{id}")
    public ResponseEntity<ExerciseVideo> getExerciseVideoById(
            @PathVariable Long id) {
        ExerciseVideo video = multimediaContentService.getExerciseVideoById(id);
        // 增加观看次数
        multimediaContentService.incrementViewCount(id);
        return ResponseEntity.ok(video);
    }
    
    // 根据动作名称获取视频
    @GetMapping("/videos/exercise/{name}")
    public ResponseEntity<List<ExerciseVideo>> getExerciseVideosByExerciseName(
            @PathVariable String name) {
        List<ExerciseVideo> videos = multimediaContentService.getExerciseVideosByExerciseName(name);
        return ResponseEntity.ok(videos);
    }
    
    // 根据难度等级获取视频
    @GetMapping("/videos/difficulty/{level}")
    public ResponseEntity<List<ExerciseVideo>> getExerciseVideosByDifficultyLevel(
            @PathVariable String level) {
        List<ExerciseVideo> videos = multimediaContentService.getExerciseVideosByDifficultyLevel(level);
        return ResponseEntity.ok(videos);
    }
    
    // 根据目标肌群获取视频
    @GetMapping("/videos/muscles/{muscles}")
    public ResponseEntity<List<ExerciseVideo>> getExerciseVideosByTargetMuscles(
            @PathVariable String muscles) {
        List<ExerciseVideo> videos = multimediaContentService.getExerciseVideosByTargetMuscles(muscles);
        return ResponseEntity.ok(videos);
    }
    
    // 获取热门视频
    @GetMapping("/videos/popular")
    public ResponseEntity<List<ExerciseVideo>> getPopularVideos() {
        List<ExerciseVideo> videos = multimediaContentService.getPopularVideos();
        return ResponseEntity.ok(videos);
    }
    
    // 获取点赞最多的视频
    @GetMapping("/videos/most-liked")
    public ResponseEntity<List<ExerciseVideo>> getMostLikedVideos() {
        List<ExerciseVideo> videos = multimediaContentService.getMostLikedVideos();
        return ResponseEntity.ok(videos);
    }
    
    // 点赞视频
    @PostMapping("/videos/{id}/like")
    public ResponseEntity<?> likeVideo(
            @PathVariable Long id) {
        multimediaContentService.incrementLikeCount(id);
        return ResponseEntity.ok().build();
    }
    
    // 创建训练日志
    @PostMapping("/logs")
    public ResponseEntity<TrainingLog> createTrainingLog(
            @RequestBody TrainingLog log) {
        TrainingLog createdLog = multimediaContentService.createTrainingLog(log);
        return ResponseEntity.ok(createdLog);
    }
    
    // 获取用户的训练日志
    @GetMapping("/logs/user/{userId}")
    public ResponseEntity<List<TrainingLog>> getTrainingLogsByUserId(
            @PathVariable Long userId) {
        List<TrainingLog> logs = multimediaContentService.getTrainingLogsByUserId(userId);
        return ResponseEntity.ok(logs);
    }
    
    // 根据计划ID获取训练日志
    @GetMapping("/logs/plan/{planId}")
    public ResponseEntity<List<TrainingLog>> getTrainingLogsByPlanId(
            @PathVariable Long planId) {
        List<TrainingLog> logs = multimediaContentService.getTrainingLogsByPlanId(planId);
        return ResponseEntity.ok(logs);
    }
    
    // 根据用户ID和日期范围获取训练日志
    @GetMapping("/logs/user/{userId}/date-range")
    public ResponseEntity<List<TrainingLog>> getTrainingLogsByUserIdAndDateRange(
            @PathVariable Long userId,
            @RequestParam Date startDate,
            @RequestParam Date endDate) {
        List<TrainingLog> logs = multimediaContentService.getTrainingLogsByUserIdAndDateRange(
                userId, startDate, endDate);
        return ResponseEntity.ok(logs);
    }
    
    // 获取用户已分享的训练日志
    @GetMapping("/logs/user/{userId}/shared")
    public ResponseEntity<List<TrainingLog>> getSharedTrainingLogsByUserId(
            @PathVariable Long userId) {
        List<TrainingLog> logs = multimediaContentService.getSharedTrainingLogsByUserId(userId);
        return ResponseEntity.ok(logs);
    }
    
    // 更新训练日志
    @PutMapping("/logs/{id}")
    public ResponseEntity<TrainingLog> updateTrainingLog(
            @PathVariable Long id, @RequestBody TrainingLog log) {
        log.setId(id);
        TrainingLog updatedLog = multimediaContentService.updateTrainingLog(log);
        return ResponseEntity.ok(updatedLog);
    }
    
    // 删除训练日志
    @DeleteMapping("/logs/{id}")
    public ResponseEntity<?> deleteTrainingLog(
            @PathVariable Long id) {
        multimediaContentService.deleteTrainingLog(id);
        return ResponseEntity.ok().build();
    }
    
    // 分享训练日志
    @PostMapping("/logs/{id}/share")
    public ResponseEntity<TrainingLog> shareTrainingLog(
            @PathVariable Long id) {
        TrainingLog sharedLog = multimediaContentService.shareTrainingLog(id);
        return ResponseEntity.ok(sharedLog);
    }
}