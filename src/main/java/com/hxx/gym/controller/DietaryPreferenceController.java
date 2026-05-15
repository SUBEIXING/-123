package com.hxx.gym.controller;

import com.hxx.gym.entity.DietaryPreference;
import com.hxx.gym.entity.User;
import com.hxx.gym.service.DietaryPreferenceService;
import com.hxx.gym.service.AuthService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/dietary-preferences")
public class DietaryPreferenceController {
    
    @Autowired
    private DietaryPreferenceService dietaryPreferenceService;
    
    @Autowired
    private AuthService authService;
    
    // 获取当前登录用户
    private User getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();
        return authService.findByUsername(username);
    }
    
    // 保存或更新饮食偏好
    @PostMapping
    public ResponseEntity<DietaryPreference> saveDietaryPreference(@RequestBody DietaryPreference preference) {
        User currentUser = getCurrentUser();
        preference.setUserId(currentUser.getId());
        return ResponseEntity.ok(dietaryPreferenceService.saveDietaryPreference(preference));
    }
    
    // 获取用户饮食偏好
    @GetMapping
    public ResponseEntity<DietaryPreference> getDietaryPreference() {
        User currentUser = getCurrentUser();
        DietaryPreference preference = dietaryPreferenceService.getDietaryPreferenceByUserId(currentUser.getId());
        return ResponseEntity.ok(preference);
    }

    // 教练获取指定用户的饮食偏好
    @GetMapping("/user/{userId}")
    public ResponseEntity<DietaryPreference> getDietaryPreferenceByUserId(@PathVariable Long userId) {
        DietaryPreference preference = dietaryPreferenceService.getDietaryPreferenceByUserId(userId);
        return ResponseEntity.ok(preference);
    }
    
    // 删除饮食偏好
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteDietaryPreference(@PathVariable Long id) {
        User currentUser = getCurrentUser();
        DietaryPreference preference = dietaryPreferenceService.getDietaryPreferenceByUserId(currentUser.getId());
        
        if (preference == null || !preference.getId().equals(id)) {
            return ResponseEntity.badRequest().build();
        }
        
        dietaryPreferenceService.deleteDietaryPreference(id);
        return ResponseEntity.ok().build();
    }
}