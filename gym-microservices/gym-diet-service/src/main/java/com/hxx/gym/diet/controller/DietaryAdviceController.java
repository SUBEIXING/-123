package com.hxx.gym.diet.controller;

import com.hxx.gym.common.result.Result;
import com.hxx.gym.diet.entity.DietaryAdvice;
import com.hxx.gym.diet.service.DietaryAdviceService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/advice")
public class DietaryAdviceController {

    @Autowired
    private DietaryAdviceService dietaryAdviceService;

    @PostMapping("/generate")
    public Result<DietaryAdvice> generateAdvice(@RequestBody DietaryAdvice advice) {
        DietaryAdvice result = dietaryAdviceService.generateAdvice(advice);
        return Result.success(result);
    }

    @GetMapping("/user/{userId}")
    public Result<DietaryAdvice> getLatestAdvice(@PathVariable Long userId) {
        DietaryAdvice advice = dietaryAdviceService.getLatestAdvice(userId);
        return Result.success(advice);
    }

    @GetMapping("/{id}")
    public Result<DietaryAdvice> getAdviceById(@PathVariable Long id) {
        DietaryAdvice advice = dietaryAdviceService.getAdviceById(id);
        return Result.success(advice);
    }

    @DeleteMapping("/{id}")
    public Result<String> deleteAdvice(@PathVariable Long id) {
        dietaryAdviceService.deleteAdvice(id);
        return Result.success("删除成功");
    }
}
