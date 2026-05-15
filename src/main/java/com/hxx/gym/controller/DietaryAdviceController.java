package com.hxx.gym.controller;

import com.hxx.gym.entity.DietaryAdvice;
import com.hxx.gym.entity.User;
import com.hxx.gym.service.DietaryAdviceService;
import com.hxx.gym.service.AuthService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/dietary-advice")
public class DietaryAdviceController {
    
    @Autowired
    private DietaryAdviceService dietaryAdviceService;
    
    @Autowired
    private AuthService authService;
    
    // 获取当前登录用户
    private User getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();
        return authService.findByUsername(username);
    }
    
    // 生成饮食建议
    @PostMapping("/generate")
    public ResponseEntity<DietaryAdvice> generateDietaryAdvice(@RequestBody(required = false) DietaryAdvice request) {
        DietaryAdvice advice = new DietaryAdvice();
        if (request != null && request.getUserId() != null) {
            advice.setUserId(request.getUserId());
        } else {
            User currentUser = getCurrentUser();
            advice.setUserId(currentUser.getId());
        }
        return ResponseEntity.ok(dietaryAdviceService.generateDietaryAdvice(advice));
    }

    // 获取饮食建议
    @GetMapping
    public ResponseEntity<DietaryAdvice> getDietaryAdvice() {
        User currentUser = getCurrentUser();
        return ResponseEntity.ok(dietaryAdviceService.getDietaryAdviceByUserId(currentUser.getId()));
    }

    // 教练获取指定用户的饮食建议
    @GetMapping("/user/{userId}")
    public ResponseEntity<DietaryAdvice> getDietaryAdviceByUserId(@PathVariable Long userId) {
        return ResponseEntity.ok(dietaryAdviceService.getDietaryAdviceByUserId(userId));
    }
}