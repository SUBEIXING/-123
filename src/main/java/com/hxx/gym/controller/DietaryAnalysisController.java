package com.hxx.gym.controller;

import com.hxx.gym.service.DietaryAnalysisService;
import com.hxx.gym.service.AuthService;
import com.hxx.gym.entity.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.Date;

@RestController
@RequestMapping("/dietary-analysis")
public class DietaryAnalysisController {
    
    @Autowired
    private DietaryAnalysisService dietaryAnalysisService;
    
    @Autowired
    private AuthService authService;
    
    // 获取当前登录用户
    private User getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();
        return authService.findByUsername(username);
    }
    
    // 分析用户某一天的饮食摄入情况
    @GetMapping("/daily/{date}")
    public ResponseEntity<DietaryAnalysisService.DietaryAnalysis> analyzeDailyDiet(@PathVariable String date) {
        User currentUser = getCurrentUser();
        try {
            Date recordDate = new Date(date);
            DietaryAnalysisService.DietaryAnalysis analysis = dietaryAnalysisService.analyzeDailyDiet(currentUser.getId(), recordDate);
            if (analysis == null) {
                return ResponseEntity.badRequest().body(null);
            }
            return ResponseEntity.ok(analysis);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(null);
        }
    }
}
