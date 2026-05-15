package com.hxx.gym.diet.feign;

import com.hxx.gym.common.result.Result;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.Map;

@FeignClient(name = "gym-ai-service", path = "/chat")
public interface AiFeignClient {

    @PostMapping("/diet/advice")
    Result<Map<String, Object>> getDietAdvice(@RequestBody Map<String, Object> request);
}
