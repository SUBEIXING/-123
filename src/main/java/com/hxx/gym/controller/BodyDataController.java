package com.hxx.gym.controller;

import com.hxx.gym.entity.BodyData;
import com.hxx.gym.entity.User;
import com.hxx.gym.service.BodyDataService;
import com.hxx.gym.service.AuthService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/user/body-data")
public class BodyDataController {
    
    @Autowired
    private BodyDataService bodyDataService;
    
    @Autowired
    private AuthService authService;
    
    // 获取当前登录用户
    private User getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();
        return authService.findByUsername(username);
    }
    
    // 录入身体数据
    @PostMapping
    public ResponseEntity<BodyData> createBodyData(@RequestBody BodyData bodyData) {
        // 设置当前用户ID
        User currentUser = getCurrentUser();
        bodyData.setUserId(currentUser.getId());
        return ResponseEntity.ok(bodyDataService.createBodyData(bodyData));
    }
    
    // 获取身体数据
    @GetMapping
    public ResponseEntity<List<BodyData>> getBodyData() {
        User currentUser = getCurrentUser();
        return ResponseEntity.ok(bodyDataService.getBodyDataByUserId(currentUser.getId()));
    }
    
    // 获取指定用户的身体数据（前端使用）
    @GetMapping("/user/{userId}")
    public ResponseEntity<List<BodyData>> getBodyDataByUserId(@PathVariable Long userId) {
        return ResponseEntity.ok(bodyDataService.getBodyDataByUserId(userId));
    }
    
    // 更新身体数据
    @PutMapping
    public ResponseEntity<BodyData> updateBodyData(@RequestBody BodyData bodyData) {
        // 确保只能更新自己的数据
        User currentUser = getCurrentUser();
        bodyData.setUserId(currentUser.getId());
        return ResponseEntity.ok(bodyDataService.updateBodyData(bodyData));
    }
}