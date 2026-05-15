package com.hxx.gym.user.controller;

import com.hxx.gym.common.result.Result;
import com.hxx.gym.user.entity.FitnessGoal;
import com.hxx.gym.user.service.FitnessGoalService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/fitness-goal")
public class FitnessGoalController {

    @Autowired
    private FitnessGoalService fitnessGoalService;

    @PostMapping
    public Result<FitnessGoal> addFitnessGoal(@RequestBody FitnessGoal fitnessGoal) {
        FitnessGoal savedGoal = fitnessGoalService.addFitnessGoal(fitnessGoal);
        return Result.success(savedGoal);
    }

    @GetMapping("/user/{userId}")
    public Result<List<FitnessGoal>> getFitnessGoalList(@PathVariable Long userId) {
        List<FitnessGoal> list = fitnessGoalService.getFitnessGoalList(userId);
        return Result.success(list);
    }

    @GetMapping("/user/{userId}/latest")
    public Result<FitnessGoal> getLatestFitnessGoal(@PathVariable Long userId) {
        FitnessGoal goal = fitnessGoalService.getLatestFitnessGoal(userId);
        return Result.success(goal);
    }

    @PutMapping
    public Result<String> updateFitnessGoal(@RequestBody FitnessGoal fitnessGoal) {
        fitnessGoalService.updateFitnessGoal(fitnessGoal);
        return Result.success("更新成功");
    }

    @DeleteMapping("/{id}")
    public Result<String> deleteFitnessGoal(@PathVariable Long id) {
        fitnessGoalService.deleteFitnessGoal(id);
        return Result.success("删除成功");
    }
}
