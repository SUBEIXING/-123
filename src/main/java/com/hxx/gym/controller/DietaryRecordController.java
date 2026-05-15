package com.hxx.gym.controller;

import com.hxx.gym.entity.DietaryRecord;
import com.hxx.gym.entity.User;
import com.hxx.gym.service.DietaryRecordService;
import com.hxx.gym.service.AuthService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.Date;
import java.util.List;

@RestController
@RequestMapping("/dietary-records")
public class DietaryRecordController {
    
    @Autowired
    private DietaryRecordService dietaryRecordService;
    
    @Autowired
    private AuthService authService;
    
    // 获取当前登录用户
    private User getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();
        return authService.findByUsername(username);
    }
    
    // 保存饮食记录
    @PostMapping
    public ResponseEntity<DietaryRecord> saveDietaryRecord(@RequestBody DietaryRecord record) {
        User currentUser = getCurrentUser();
        record.setUserId(currentUser.getId());
        return ResponseEntity.ok(dietaryRecordService.saveDietaryRecord(record));
    }
    
    // 更新饮食记录
    @PutMapping("/{id}")
    public ResponseEntity<DietaryRecord> updateDietaryRecord(@PathVariable Long id, @RequestBody DietaryRecord record) {
        User currentUser = getCurrentUser();
        DietaryRecord existingRecord = dietaryRecordService.getDietaryRecordById(id);
        
        if (existingRecord == null || !existingRecord.getUserId().equals(currentUser.getId())) {
            return ResponseEntity.badRequest().build();
        }
        
        record.setId(id);
        record.setUserId(currentUser.getId());
        return ResponseEntity.ok(dietaryRecordService.updateDietaryRecord(record));
    }
    
    // 删除饮食记录
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteDietaryRecord(@PathVariable Long id) {
        User currentUser = getCurrentUser();
        DietaryRecord existingRecord = dietaryRecordService.getDietaryRecordById(id);
        
        if (existingRecord == null || !existingRecord.getUserId().equals(currentUser.getId())) {
            return ResponseEntity.badRequest().build();
        }
        
        dietaryRecordService.deleteDietaryRecord(id);
        return ResponseEntity.ok().build();
    }
    
    // 获取饮食记录详情
    @GetMapping("/{id}")
    public ResponseEntity<DietaryRecord> getDietaryRecord(@PathVariable Long id) {
        User currentUser = getCurrentUser();
        DietaryRecord record = dietaryRecordService.getDietaryRecordById(id);
        
        if (record == null || !record.getUserId().equals(currentUser.getId())) {
            return ResponseEntity.badRequest().build();
        }
        
        return ResponseEntity.ok(record);
    }
    
    // 获取用户某一天的饮食记录
    @GetMapping("/date/{date}")
    public ResponseEntity<List<DietaryRecord>> getDietaryRecordsByDate(@PathVariable String date) {
        User currentUser = getCurrentUser();
        try {
            Date recordDate = new Date(date);
            List<DietaryRecord> records = dietaryRecordService.getDietaryRecordsByDate(currentUser.getId(), recordDate);
            return ResponseEntity.ok(records);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }
    
    // 获取用户某一日期范围内的饮食记录
    @GetMapping("/range")
    public ResponseEntity<List<DietaryRecord>> getDietaryRecordsByDateRange(
            @RequestParam String startDate, 
            @RequestParam String endDate) {
        User currentUser = getCurrentUser();
        try {
            Date start = new Date(startDate);
            Date end = new Date(endDate);
            List<DietaryRecord> records = dietaryRecordService.getDietaryRecordsByDateRange(currentUser.getId(), start, end);
            return ResponseEntity.ok(records);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }
    
    // 获取用户所有饮食记录
    @GetMapping
    public ResponseEntity<List<DietaryRecord>> getAllDietaryRecords() {
        User currentUser = getCurrentUser();
        List<DietaryRecord> records = dietaryRecordService.getAllDietaryRecords(currentUser.getId());
        return ResponseEntity.ok(records);
    }
    
    // 计算用户某一天的营养摄入总和
    @GetMapping("/nutrition/{date}")
    public ResponseEntity<DietaryRecordService.NutritionalSummary> calculateDailyNutrition(@PathVariable String date) {
        User currentUser = getCurrentUser();
        try {
            Date recordDate = new Date(date);
            DietaryRecordService.NutritionalSummary summary = dietaryRecordService.calculateDailyNutrition(currentUser.getId(), recordDate);
            return ResponseEntity.ok(summary);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }
}