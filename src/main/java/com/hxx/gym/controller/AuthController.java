package com.hxx.gym.controller;

import com.hxx.gym.entity.LoginRequest;
import com.hxx.gym.entity.LoginResponse;
import com.hxx.gym.entity.User;
import com.hxx.gym.service.AuthService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/user/auth")
public class AuthController {
    
    @Autowired
    private AuthService authService;
    
    // 用户注册
    @PostMapping("/register")
    public ResponseEntity<User> register(@RequestBody User user) {
        return ResponseEntity.ok(authService.register(user));
    }
    
    // 用户登录
    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(@RequestBody LoginRequest loginRequest) {
        return ResponseEntity.ok(authService.login(loginRequest.getUsername(), loginRequest.getPassword()));
    }
    
    // 重置密码
    @PostMapping("/reset-password")
    public ResponseEntity<User> resetPassword(@RequestParam String email, @RequestParam String newPassword) {
        User user = authService.resetPassword(email, newPassword);
        if (user != null) {
            return ResponseEntity.ok(user);
        } else {
            return ResponseEntity.notFound().build();
        }
    }
    
    // 获取当前用户信息
    @GetMapping("/current-user")
    public ResponseEntity<User> getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();
        User user = authService.findByUsername(username);
        return ResponseEntity.ok(user);
    }
    
    // 更新用户教练
    @PutMapping("/update-trainer")
    public ResponseEntity<User> updateTrainer(@RequestParam Long trainerId) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();
        User user = authService.findByUsername(username);
        
        // 设置新的教练ID
        user.setTrainerId(trainerId);
        User updatedUser = authService.updateUser(user);
        
        return ResponseEntity.ok(updatedUser);
    }
    
    // 获取所有教练列表
    @GetMapping("/trainers")
    public ResponseEntity<List<User>> getTrainers() {
        List<User> trainers = authService.getTrainers();
        return ResponseEntity.ok(trainers);
    }
    
    // 提交教练申请
    @PostMapping("/submit-coach-application")
    public ResponseEntity<User> submitCoachApplication(@RequestParam String reason) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();
        User user = authService.findByUsername(username);
        
        User updatedUser = authService.submitCoachApplication(user, reason);
        return ResponseEntity.ok(updatedUser);
    }
    
    // 获取用户的教练申请状态
    @GetMapping("/coach-application-status")
    public ResponseEntity<User> getCoachApplicationStatus() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();
        User user = authService.findByUsername(username);
        
        return ResponseEntity.ok(user);
    }
}