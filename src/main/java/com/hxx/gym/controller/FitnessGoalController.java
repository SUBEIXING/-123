package com.hxx.gym.controller;

import com.hxx.gym.entity.FitnessGoal;
import com.hxx.gym.entity.User;
import com.hxx.gym.service.FitnessGoalService;
import com.hxx.gym.service.AuthService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/user/fitness-goal")
public class FitnessGoalController {
    
    @Autowired
    private FitnessGoalService fitnessGoalService;
    
    @Autowired
    private AuthService authService;
    
    // 获取当前登录用户
    private User getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();
        return authService.findByUsername(username);
    }
    
    // 设置健身目标
    @PostMapping
    public ResponseEntity<FitnessGoal> setFitnessGoal(@RequestBody FitnessGoal fitnessGoal) {
        // 设置当前用户ID
        User currentUser = getCurrentUser();
        fitnessGoal.setUserId(currentUser.getId());
        return ResponseEntity.ok(fitnessGoalService.setFitnessGoal(fitnessGoal));
    }
    
    // 获取健身目标
    @GetMapping
    public ResponseEntity<FitnessGoal> getFitnessGoal() {
        User currentUser = getCurrentUser();
        return ResponseEntity.ok(fitnessGoalService.getFitnessGoalByUserId(currentUser.getId()));
    }
    
    // 获取指定用户的最新健身目标（前端使用）
    @GetMapping("/user/{userId}/latest")
    public ResponseEntity<FitnessGoal> getLatestFitnessGoalByUserId(@PathVariable Long userId) {
        return ResponseEntity.ok(fitnessGoalService.getFitnessGoalByUserId(userId));
    }
    
    // 更新健身目标
    @PutMapping
    public ResponseEntity<FitnessGoal> updateFitnessGoal(@RequestBody FitnessGoal fitnessGoal) {
        // 确保只能更新自己的数据
        User currentUser = getCurrentUser();
        fitnessGoal.setUserId(currentUser.getId());
        return ResponseEntity.ok(fitnessGoalService.updateFitnessGoal(fitnessGoal));
    }
}