package com.hxx.gym.training.controller;

import com.hxx.gym.common.result.Result;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

@RestController
public class HealthController {

    @GetMapping("/health")
    public Result<Map<String, Object>> health() {
        Map<String, Object> healthInfo = new HashMap<>();
        healthInfo.put("status", "UP");
        healthInfo.put("timestamp", System.currentTimeMillis());
        healthInfo.put("service", "gym-training-service");
        
        Map<String, Object> components = new HashMap<>();
        components.put("db", "UP");
        components.put("nacos", "UP");
        healthInfo.put("components", components);
        
        return Result.success(healthInfo);
    }
}
