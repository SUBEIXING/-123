package com.hxx.gym.controller;

import com.hxx.gym.entity.NutritionPlan;
import com.hxx.gym.entity.NutritionPlanDetail;
import com.hxx.gym.service.NutritionPlanService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/nutrition/plan")
public class NutritionPlanController {
    
    @Autowired
    private NutritionPlanService nutritionPlanService;
    
    // 手动创建营养计划（教练发布）
    @PostMapping
    public ResponseEntity<NutritionPlan> createNutritionPlan(@RequestBody NutritionPlan plan) {
        NutritionPlan saved = nutritionPlanService.createNutritionPlan(plan);
        return ResponseEntity.ok(saved);
    }

    // 生成营养计划
    @PostMapping("/generate/{userId}")
    public ResponseEntity<NutritionPlan> generateNutritionPlan(
            @PathVariable Long userId) {
        NutritionPlan plan = nutritionPlanService.generateNutritionPlan(userId);
        return ResponseEntity.ok(plan);
    }
    
    // 获取用户营养计划列表
    @GetMapping("/user/{userId}")
    public ResponseEntity<List<NutritionPlan>> getNutritionPlansByUserId(
            @PathVariable Long userId) {
        List<NutritionPlan> plans = nutritionPlanService.getNutritionPlansByUserId(userId);
        return ResponseEntity.ok(plans);
    }
    
    // 获取营养计划详情
    @GetMapping("/{id}")
    public ResponseEntity<NutritionPlan> getNutritionPlanById(
            @PathVariable Long id) {
        NutritionPlan plan = nutritionPlanService.getNutritionPlanById(id);
        return ResponseEntity.ok(plan);
    }
    
    // 获取营养计划的详细内容
    @GetMapping("/{id}/details")
    public ResponseEntity<List<NutritionPlanDetail>> getNutritionPlanDetails(
            @PathVariable Long id) {
        List<NutritionPlanDetail> details = nutritionPlanService.getNutritionPlanDetails(id);
        return ResponseEntity.ok(details);
    }

    // 批量添加营养计划详情
    @PostMapping("/{planId}/details")
    public ResponseEntity<List<NutritionPlanDetail>> addNutritionPlanDetails(
            @PathVariable Long planId, @RequestBody List<NutritionPlanDetail> details) {
        for (NutritionPlanDetail detail : details) {
            detail.setPlanId(planId);
        }
        List<NutritionPlanDetail> saved = nutritionPlanService.saveNutritionPlanDetails(details);
        return ResponseEntity.ok(saved);
    }
    
    // 更新营养计划
    @PutMapping("/{id}")
    public ResponseEntity<NutritionPlan> updateNutritionPlan(
            @PathVariable Long id, @RequestBody NutritionPlan plan) {
        plan.setId(id);
        NutritionPlan updatedPlan = nutritionPlanService.updateNutritionPlan(plan);
        return ResponseEntity.ok(updatedPlan);
    }
    
    // 删除营养计划
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteNutritionPlan(
            @PathVariable Long id) {
        nutritionPlanService.deleteNutritionPlan(id);
        return ResponseEntity.ok().build();
    }
}