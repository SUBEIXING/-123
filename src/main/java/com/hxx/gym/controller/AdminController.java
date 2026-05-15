package com.hxx.gym.controller;

import com.hxx.gym.entity.User;
import com.hxx.gym.service.AuthService;
import com.hxx.gym.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/admin")
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {
    
    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private AuthService authService;
    
    // 获取所有用户
    @GetMapping("/users")
    public ResponseEntity<List<User>> getUsers() {
        List<User> users = userRepository.findAll();
        return ResponseEntity.ok(users);
    }
    
    // 获取所有教练
    @GetMapping("/trainers")
    public ResponseEntity<List<User>> getTrainers() {
        List<User> trainers = userRepository.findByRole("TRAINER");
        return ResponseEntity.ok(trainers);
    }
    
    // 更新用户角色
    @PutMapping("/users/{userId}/role")
    public ResponseEntity<User> updateUserRole(@PathVariable Long userId, @RequestParam String role) {
        // 验证角色是否合法
        if (!role.equals("USER") && !role.equals("TRAINER") && !role.equals("ADMIN")) {
            return ResponseEntity.badRequest().body(null);
        }
        
        User user = userRepository.findById(userId).orElse(null);
        if (user == null) {
            return ResponseEntity.notFound().build();
        }
        
        user.setRole(role);
        User updatedUser = authService.updateUser(user);
        return ResponseEntity.ok(updatedUser);
    }
    
    // 更改用户状态
    @PutMapping("/users/{userId}/status")
    public ResponseEntity<User> updateUserStatus(@PathVariable Long userId) {
        // 可以添加用户状态管理功能
        return ResponseEntity.ok().build();
    }
    
    // 获取教练申请列表
    @GetMapping("/coach-applications")
    public ResponseEntity<List<User>> getCoachApplications(@RequestParam(required = false) String status) {
        List<User> applications;
        if (status != null) {
            applications = authService.getCoachApplications(status);
        } else {
            applications = authService.getAllCoachApplications();
        }
        return ResponseEntity.ok(applications);
    }
    
    // 处理教练申请
    @PutMapping("/coach-applications/{userId}")
    public ResponseEntity<User> processCoachApplication(@PathVariable Long userId, @RequestParam String status) {
        // 验证状态是否合法
        if (!status.equals("APPROVED") && !status.equals("REJECTED")) {
            return ResponseEntity.badRequest().body(null);
        }
        
        User updatedUser = authService.processCoachApplication(userId, status);
        if (updatedUser == null) {
            return ResponseEntity.notFound().build();
        }
        
        return ResponseEntity.ok(updatedUser);
    }
}
