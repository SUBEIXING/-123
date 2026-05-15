package com.hxx.gym.training.service;

import com.hxx.gym.training.feign.UserFeignClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

@Service
public class UserInfoService {

    @Autowired
    private UserFeignClient userFeignClient;

    public Map<String, Object> getUserInfoById(Long userId) {
        try {
            var result = userFeignClient.getUserById(userId);
            if (result != null && result.getCode() == 200) {
                return (Map<String, Object>) result.getData();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        
        Map<String, Object> defaultInfo = new HashMap<>();
        defaultInfo.put("userId", userId);
        defaultInfo.put("username", "用户" + userId);
        return defaultInfo;
    }

    public String getUsernameById(Long userId) {
        Map<String, Object> userInfo = getUserInfoById(userId);
        return (String) userInfo.getOrDefault("username", "未知用户");
    }
}
