package com.hxx.gym.training.controller;

import com.hxx.gym.common.result.Result;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/training/sync")
public class TrainingSyncController {

    @PostMapping("/progress")
    public Result<String> syncProgress(@RequestBody Map<String, Object> data) {
        System.out.println("同步训练进度: " + data);
        return Result.success("同步成功");
    }

    @PostMapping("/exercise")
    public Result<String> syncExercise(@RequestBody Map<String, Object> data) {
        System.out.println("同步动作更新: " + data);
        return Result.success("同步成功");
    }
}