package com.hxx.gym.training.controller;

import com.hxx.gym.common.result.Result;
import com.hxx.gym.training.entity.TrainingAnalysis;
import com.hxx.gym.training.service.TrainingAnalysisService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.util.Date;
import java.util.List;

@RestController
@RequestMapping("/analysis")
public class TrainingAnalysisController {

    @Autowired
    private TrainingAnalysisService analysisService;

    @PostMapping("/user/{userId}")
    public Result<TrainingAnalysis> analyzeTraining(
            @PathVariable Long userId,
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") Date startDate,
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") Date endDate) {
        TrainingAnalysis analysis = analysisService.analyzeTraining(userId, startDate, endDate);
        return Result.success(analysis);
    }

    @GetMapping("/user/{userId}/latest")
    public Result<TrainingAnalysis> getLatestAnalysis(@PathVariable Long userId) {
        TrainingAnalysis analysis = analysisService.getLatestAnalysis(userId);
        return Result.success(analysis);
    }

    @GetMapping("/user/{userId}")
    public Result<List<TrainingAnalysis>> getAnalysisList(@PathVariable Long userId) {
        List<TrainingAnalysis> list = analysisService.getAnalysisList(userId);
        return Result.success(list);
    }

    @GetMapping("/user/{userId}/range")
    public Result<List<TrainingAnalysis>> getAnalysisByDateRange(
            @PathVariable Long userId,
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") Date startDate,
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") Date endDate) {
        List<TrainingAnalysis> list = analysisService.getAnalysisByDateRange(userId, startDate, endDate);
        return Result.success(list);
    }

    @GetMapping("/suggestions")
    public Result<TrainingAnalysis> getSuggestions(@RequestParam Long userId) {
        TrainingAnalysis analysis = analysisService.getLatestAnalysis(userId);
        return Result.success(analysis);
    }

    @PostMapping("/generate-suggestions")
    public Result<TrainingAnalysis> generateSuggestions(@RequestBody java.util.Map<String, Object> request) {
        Long userId = Long.valueOf(request.get("userId").toString());
        Date endDate = new Date();
        Date startDate = new Date(System.currentTimeMillis() - 30L * 24 * 3600 * 1000);
        TrainingAnalysis analysis = analysisService.analyzeTraining(userId, startDate, endDate);
        if (analysis == null) {
            analysis = new TrainingAnalysis();
            analysis.setUserId(userId);
            analysis.setSuggestions("暂无足够训练数据生成建议，请先完成一些训练记录。");
        }
        return Result.success(analysis);
    }
}
