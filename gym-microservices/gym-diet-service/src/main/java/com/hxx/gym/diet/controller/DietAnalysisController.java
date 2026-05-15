package com.hxx.gym.diet.controller;

import com.hxx.gym.common.result.Result;
import com.hxx.gym.diet.entity.DietAnalysis;
import com.hxx.gym.diet.service.DietAnalysisService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

@RestController
@RequestMapping("/api/dietary-analysis")
public class DietAnalysisController {

    @Autowired
    private DietAnalysisService dietAnalysisService;

    @PostMapping("/user/{userId}")
    public Result<String> generateAnalysis(
            @PathVariable Long userId,
            @RequestParam String startDate,
            @RequestParam String endDate) {
        try {
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
            Date start = sdf.parse(startDate);
            Date end = sdf.parse(endDate);
            dietAnalysisService.analyzeDiet(userId, start, end);
            return Result.success("生成成功");
        } catch (ParseException e) {
            e.printStackTrace();
            return Result.error("日期格式错误");
        }
    }

    @GetMapping("/user/{userId}/latest")
    public Result<DietAnalysis> getLatestAnalysis(@PathVariable Long userId) {
        DietAnalysis analysis = dietAnalysisService.getLatestAnalysis(userId);
        return Result.success(analysis);
    }

    @GetMapping("/user/{userId}")
    public Result<List<DietAnalysis>> getAnalysisList(@PathVariable Long userId) {
        List<DietAnalysis> analysisList = dietAnalysisService.getAnalysisList(userId);
        return Result.success(analysisList);
    }

    @GetMapping("/user/{userId}/range")
    public Result<List<DietAnalysis>> getAnalysisByDateRange(
            @PathVariable Long userId,
            @RequestParam String startDate,
            @RequestParam String endDate) {
        try {
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
            Date start = sdf.parse(startDate);
            Date end = sdf.parse(endDate);
            List<DietAnalysis> analysisList = dietAnalysisService.getAnalysisByDateRange(userId, start, end);
            return Result.success(analysisList);
        } catch (ParseException e) {
            e.printStackTrace();
            return Result.error("日期格式错误");
        }
    }
}
