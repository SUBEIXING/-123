package com.hxx.gym.controller;

import com.hxx.gym.entity.User;
import com.hxx.gym.service.AuthService;
import com.hxx.gym.repository.UserRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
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
    public ResponseEntity<?> updateUserRole(@PathVariable Long userId, @RequestParam String role) {
        log.info("管理员更新用户{}的角色为{}", userId, role);
        
        if (!role.equals("USER") && !role.equals("TRAINER") && !role.equals("ADMIN")) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("message", "无效的角色值");
            return ResponseEntity.badRequest().body(error);
        }
        
        User user = userRepository.findById(userId).orElse(null);
        if (user == null) {
            return ResponseEntity.notFound().build();
        }
        
        user.setRole(role);
        User updatedUser = authService.updateUser(user);
        return ResponseEntity.ok(updatedUser);
    }
    
    // 更新用户状态
    @PutMapping("/users/{userId}/status")
    public ResponseEntity<?> updateUserStatus(@PathVariable Long userId, @RequestParam String status) {
        log.info("管理员更新用户{}的状态为{}", userId, status);
        
        User user = userRepository.findById(userId).orElse(null);
        if (user == null) {
            return ResponseEntity.notFound().build();
        }
        
        // 验证状态值
        if (!isValidStatus(status)) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("message", "无效的状态值");
            return ResponseEntity.badRequest().body(error);
        }
        
        user.setStatus(status);
        
        // 如果是封禁状态，记录封禁时间和原因
        if ("SUSPENDED".equals(status)) {
            user.setSuspensionTime(new java.util.Date());
            user.setSuspensionReason("管理员操作");
        } else if ("ACTIVE".equals(status)) {
            // 如果恢复活跃，清除封禁信息
            user.setSuspensionReason(null);
            user.setSuspensionTime(null);
        }
        
        User updatedUser = authService.updateUser(user);
        log.info("用户{}状态更新成功: {}", userId, status);
        
        return ResponseEntity.ok(updatedUser);
    }
    
    // 封禁用户（带原因）
    @PostMapping("/users/{userId}/suspend")
    public ResponseEntity<?> suspendUser(@PathVariable Long userId, @RequestBody(required = false) Map<String, String> body) {
        log.info("管理员封禁用户{}", userId);
        
        User user = userRepository.findById(userId).orElse(null);
        if (user == null) {
            return ResponseEntity.notFound().build();
        }
        
        user.setStatus("SUSPENDED");
        user.setSuspensionTime(new java.util.Date());
        user.setSuspensionReason(body != null ? body.get("reason") : "管理员封禁");
        
        User updatedUser = authService.updateUser(user);
        log.info("用户{}封禁成功", userId);
        
        return ResponseEntity.ok(updatedUser);
    }
    
    // 解封用户
    @PostMapping("/users/{userId}/unsuspend")
    public ResponseEntity<?> unsuspendUser(@PathVariable Long userId) {
        log.info("管理员解封用户{}", userId);
        
        User user = userRepository.findById(userId).orElse(null);
        if (user == null) {
            return ResponseEntity.notFound().build();
        }
        
        user.setStatus("ACTIVE");
        user.setSuspensionReason(null);
        user.setSuspensionTime(null);
        
        User updatedUser = authService.updateUser(user);
        log.info("用户{}解封成功", userId);
        
        return ResponseEntity.ok(updatedUser);
    }
    
    // 根据状态筛选用户
    @GetMapping("/users/filter")
    public ResponseEntity<List<User>> getUsersByStatus(@RequestParam String status) {
        log.info("获取状态为{}的用户列表", status);
        
        if (!isValidStatus(status)) {
            return ResponseEntity.badRequest().build();
        }
        
        List<User> users = userRepository.findByStatus(status);
        return ResponseEntity.ok(users);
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
    public ResponseEntity<?> processCoachApplication(@PathVariable Long userId, @RequestParam String status) {
        log.info("处理教练申请，用户{}，状态{}", userId, status);
        
        if (!status.equals("APPROVED") && !status.equals("REJECTED")) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("message", "无效的状态值");
            return ResponseEntity.badRequest().body(error);
        }
        
        User updatedUser = authService.processCoachApplication(userId, status);
        if (updatedUser == null) {
            return ResponseEntity.notFound().build();
        }
        
        return ResponseEntity.ok(updatedUser);
    }
    
    /**
     * 验证状态值是否有效
     */
    private boolean isValidStatus(String status) {
        return "ACTIVE".equals(status) || "INACTIVE".equals(status) 
            || "SUSPENDED".equals(status) || "DELETED".equals(status);
    }
}
