package com.hxx.gym.training.controller;

import com.hxx.gym.common.result.Result;
import com.hxx.gym.training.entity.TrainingPlanDetail;
import com.hxx.gym.training.service.TrainingPlanDetailService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/detail")
public class TrainingPlanDetailController {

    @Autowired
    private TrainingPlanDetailService detailService;

    @PostMapping("/batch")
    public Result<String> addDetails(@RequestBody List<TrainingPlanDetail> details) {
        detailService.addDetails(details);
        return Result.success("添加成功");
    }

    @GetMapping("/plan/{planId}")
    public Result<List<TrainingPlanDetail>> getDetailsByPlan(@PathVariable Long planId) {
        List<TrainingPlanDetail> list = detailService.getDetailsByPlanId(planId);
        return Result.success(list);
    }

    @GetMapping("/plan/{planId}/day/{dayNumber}")
    public Result<List<TrainingPlanDetail>> getDetailsByDay(
            @PathVariable Long planId,
            @PathVariable Integer dayNumber) {
        List<TrainingPlanDetail> list = detailService.getDetailsByPlanIdAndDayNumber(planId, dayNumber);
        return Result.success(list);
    }

    @GetMapping("/{id}")
    public Result<TrainingPlanDetail> getDetailById(@PathVariable Long id) {
        TrainingPlanDetail detail = detailService.getDetailById(id);
        return Result.success(detail);
    }

    @PutMapping
    public Result<String> updateDetail(@RequestBody TrainingPlanDetail detail) {
        detailService.updateDetail(detail);
        return Result.success("更新成功");
    }

    @DeleteMapping("/{id}")
    public Result<String> deleteDetail(@PathVariable Long id) {
        detailService.deleteDetail(id);
        return Result.success("删除成功");
    }

    @DeleteMapping("/plan/{planId}")
    public Result<String> deleteDetailsByPlan(@PathVariable Long planId) {
        detailService.deleteDetailsByPlanId(planId);
        return Result.success("删除成功");
    }
}
