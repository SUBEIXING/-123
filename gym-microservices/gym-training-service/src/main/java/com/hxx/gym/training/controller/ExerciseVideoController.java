package com.hxx.gym.training.controller;

import com.hxx.gym.common.result.Result;
import com.hxx.gym.training.entity.ExerciseVideo;
import com.hxx.gym.training.service.ExerciseVideoService;
import com.hxx.gym.training.service.FileService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/multimedia/videos")
public class ExerciseVideoController {

    @Autowired
    private ExerciseVideoService exerciseVideoService;

    @Autowired
    private FileService fileService;

    @GetMapping
    public Result<List<ExerciseVideo>> getAllVideos() {
        List<ExerciseVideo> videos = exerciseVideoService.getAllVideos();
        return Result.success(videos);
    }

    @GetMapping("/{id}")
    public Result<ExerciseVideo> getVideoById(@PathVariable Long id) {
        ExerciseVideo video = exerciseVideoService.getVideoById(id);
        return Result.success(video);
    }

    @PostMapping("/{id}/view")
    public Result<Void> incrementViewCount(@PathVariable Long id) {
        exerciseVideoService.incrementViewCount(id);
        return Result.success();
    }

    @PostMapping("/{id}/like")
    public Result<Void> incrementLikeCount(@PathVariable Long id) {
        exerciseVideoService.incrementLikeCount(id);
        return Result.success();
    }

    @PostMapping("/init")
    public Result<Void> initVideos(@RequestParam(defaultValue = "false") boolean force) {
        exerciseVideoService.initVideos(force);
        return Result.success();
    }

    @PostMapping("/upload")
    public Result<ExerciseVideo> uploadVideo(
            @RequestParam("file") MultipartFile file,
            @RequestParam("exerciseName") String exerciseName,
            @RequestParam("videoTitle") String videoTitle,
            @RequestParam(value = "description", required = false) String description,
            @RequestParam("difficultyLevel") String difficultyLevel,
            @RequestParam("targetMuscles") String targetMuscles,
            @RequestParam(value = "duration", defaultValue = "0") int duration) {

        String videoUrl = fileService.uploadFile(file);

        ExerciseVideo video = new ExerciseVideo();
        video.setExerciseName(exerciseName);
        video.setVideoTitle(videoTitle);
        video.setDescription(description);
        video.setDifficultyLevel(difficultyLevel);
        video.setTargetMuscles(targetMuscles);
        video.setDuration(duration);
        video.setVideoUrl(videoUrl);

        ExerciseVideo saved = exerciseVideoService.createVideo(video);
        return Result.success(saved);
    }

    @PutMapping("/{id}")
    public Result<ExerciseVideo> updateVideo(@PathVariable Long id, @RequestBody ExerciseVideo video) {
        video.setId(id);
        ExerciseVideo updated = exerciseVideoService.updateVideo(video);
        return Result.success(updated);
    }

    @DeleteMapping("/{id}")
    public Result<Void> deleteVideo(@PathVariable Long id) {
        exerciseVideoService.deleteVideo(id);
        return Result.success();
    }
}