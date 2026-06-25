package com.hxx.gym.training.feign;

import com.hxx.gym.common.result.Result;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.List;
import java.util.Map;

@FeignClient(name = "gym-user-service", path = "/user")
public interface UserFeignClient {

    @GetMapping("/{id}")
    Result<Map<String, Object>> getUserById(@PathVariable("id") Long id);

    @GetMapping("/students/by-trainer/{trainerId}")
    Result<List<Long>> getStudentIdsByTrainerId(@PathVariable("trainerId") Long trainerId);
}
