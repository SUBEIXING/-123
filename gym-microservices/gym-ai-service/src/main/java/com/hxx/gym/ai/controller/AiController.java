package com.hxx.gym.ai.controller;

import com.hxx.gym.common.result.Result;
import com.hxx.gym.ai.service.AiService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/chat")
public class AiController {

    @Autowired
    private AiService aiService;

    @PostMapping
    public Result<Map<String, Object>> chat(@RequestBody Map<String, Object> request) {
        Map<String, Object> response = aiService.chat(request);
        return Result.success(response);
    }

    @PostMapping("/fitness/advice")
    public Result<Map<String, Object>> getFitnessAdvice(@RequestBody Map<String, Object> request) {
        Map<String, Object> response = aiService.getFitnessAdvice(request);
        return Result.success(response);
    }

    @PostMapping("/diet/advice")
    public Result<Map<String, Object>> getDietAdvice(@RequestBody Map<String, Object> request) {
        Map<String, Object> response = aiService.getDietAdvice(request);
        return Result.success(response);
    }
}
