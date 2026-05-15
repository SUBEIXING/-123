package com.hxx.gym.training.controller;

import com.hxx.gym.common.result.Result;
import com.hxx.gym.training.entity.ExerciseVideo;
import com.hxx.gym.training.service.ExerciseVideoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/multimedia/videos")
public class ExerciseVideoController {

    @Autowired
    private ExerciseVideoService exerciseVideoService;

    // 获取所有视频
    @GetMapping
    public Result<List<ExerciseVideo>> getAllVideos() {
        List<ExerciseVideo> videos = exerciseVideoService.getAllVideos();
        return Result.success(videos);
    }

    // 根据ID获取视频
    @GetMapping("/{id}")
    public Result<ExerciseVideo> getVideoById(@PathVariable Long id) {
        ExerciseVideo video = exerciseVideoService.getVideoById(id);
        return Result.success(video);
    }

    // 增加视频观看次数
    @PostMapping("/{id}/view")
    public Result<Void> incrementViewCount(@PathVariable Long id) {
        exerciseVideoService.incrementViewCount(id);
        return Result.success();
    }

    // 增加视频点赞次数
    @PostMapping("/{id}/like")
    public Result<Void> incrementLikeCount(@PathVariable Long id) {
        exerciseVideoService.incrementLikeCount(id);
        return Result.success();
    }

    // 初始化视频数据
    @PostMapping("/init")
    public Result<Void> initVideos() {
        exerciseVideoService.initVideos();
        return Result.success();
    }
}