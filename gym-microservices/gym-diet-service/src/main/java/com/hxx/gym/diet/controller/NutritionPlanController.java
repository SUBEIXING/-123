package com.hxx.gym.diet.controller;

import com.hxx.gym.common.result.Result;
import com.hxx.gym.diet.mapper.NutritionPlanDetailMapper;
import com.hxx.gym.diet.service.NutritionPlanService;
import com.hxx.gym.entity.NutritionPlan;
import com.hxx.gym.entity.NutritionPlanDetail;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Date;
import java.util.List;

@RestController
@RequestMapping("/api/nutrition/plan")
public class NutritionPlanController {

    @Autowired
    private NutritionPlanService nutritionPlanService;

    @Autowired
    private NutritionPlanDetailMapper nutritionPlanDetailMapper;

    @PostMapping
    public Result<NutritionPlan> createPlan(@RequestBody NutritionPlan plan) {
        if (plan.getCreateTime() == null) {
            plan.setCreateTime(new Date());
        }
        if (plan.getUpdateTime() == null) {
            plan.setUpdateTime(new Date());
        }
        NutritionPlan result = nutritionPlanService.generatePlan(plan);
        return Result.success(result);
    }

    @GetMapping("/user/{userId}")
    public Result<NutritionPlan> getLatestPlan(@PathVariable Long userId) {
        NutritionPlan plan = nutritionPlanService.getLatestPlan(userId);
        return Result.success(plan);
    }

    @GetMapping("/list/user/{userId}")
    public Result<List<NutritionPlan>> getPlanList(@PathVariable Long userId) {
        List<NutritionPlan> planList = nutritionPlanService.getPlanList(userId);
        return Result.success(planList);
    }

    @GetMapping("/{id}")
    public Result<NutritionPlan> getPlanById(@PathVariable Long id) {
        NutritionPlan plan = nutritionPlanService.getPlanById(id);
        return Result.success(plan);
    }

    @GetMapping("/{id}/details")
    public Result<List<NutritionPlanDetail>> getPlanDetails(@PathVariable Long id) {
        List<NutritionPlanDetail> details = nutritionPlanDetailMapper.findByPlanId(id);
        return Result.success(details);
    }

    @PutMapping
    public Result<String> updatePlan(@RequestBody NutritionPlan plan) {
        nutritionPlanService.updatePlan(plan);
        return Result.success("更新成功");
    }

    @DeleteMapping("/{id}")
    public Result<String> deletePlan(@PathVariable Long id) {
        nutritionPlanService.deletePlan(id);
        return Result.success("删除成功");
    }
}
