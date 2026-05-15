package com.hxx.gym.repository;

import com.hxx.gym.entity.ExerciseVideo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ExerciseVideoRepository extends JpaRepository<ExerciseVideo, Long> {
    // 根据动作名称获取视频
    List<ExerciseVideo> findByExerciseName(String exerciseName);
    
    // 根据难度等级获取视频
    List<ExerciseVideo> findByDifficultyLevel(String difficultyLevel);
    
    // 根据目标肌群获取视频
    List<ExerciseVideo> findByTargetMuscles(String targetMuscles);
    
    // 按观看次数排序获取视频
    List<ExerciseVideo> findAllByOrderByViewCountDesc();
    
    // 按点赞次数排序获取视频
    List<ExerciseVideo> findAllByOrderByLikeCountDesc();
}