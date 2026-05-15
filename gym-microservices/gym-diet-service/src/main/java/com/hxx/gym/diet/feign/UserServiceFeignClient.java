package com.hxx.gym.diet.feign;

import com.hxx.gym.common.result.Result;
import com.hxx.gym.entity.BodyData;
import com.hxx.gym.entity.FitnessGoal;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestHeader;

@FeignClient(name = "gym-user-service", contextId = "userServiceFeignClient")
public interface UserServiceFeignClient {
    
    @GetMapping("/body-data/user/{userId}/latest")
    Result<BodyData> getLatestBodyData(@PathVariable Long userId);
    
    @GetMapping("/fitness-goal/user/{userId}/latest")
    Result<FitnessGoal> getLatestFitnessGoal(@PathVariable Long userId);
}
