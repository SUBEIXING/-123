package com.hxx.gym.controller;

import com.hxx.gym.entity.ShareRecord;
import com.hxx.gym.service.SocialAndIncentiveService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/api/social")
public class SocialAndIncentiveController {

    @Autowired
    private SocialAndIncentiveService socialAndIncentiveService;

    /**
     * 分享训练记录
     */
    @PostMapping("/share/record/{recordId}")
    public ResponseEntity<?> shareTrainingRecord(
            @RequestParam Long userId,
            @PathVariable Long recordId,
            @RequestParam(required = false) String platform) {
        try {
            Map<String, Object> result = socialAndIncentiveService.shareTrainingRecord(userId, recordId, platform);
            return ResponseEntity.ok(result);
        } catch (IllegalArgumentException e) {
            log.warn("分享训练记录失败: {}", e.getMessage());
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }

    /**
     * 分享训练计划
     */
    @PostMapping("/share/plan/{planId}")
    public ResponseEntity<?> shareTrainingPlan(
            @RequestParam Long userId,
            @PathVariable Long planId,
            @RequestParam(required = false) String platform) {
        try {
            Map<String, Object> result = socialAndIncentiveService.shareTrainingPlan(userId, planId, platform);
            return ResponseEntity.ok(result);
        } catch (IllegalArgumentException e) {
            log.warn("分享训练计划失败: {}", e.getMessage());
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }

    /**
     * 分享成就
     */
    @PostMapping("/share/achievement/{achievementId}")
    public ResponseEntity<?> shareAchievement(
            @RequestParam Long userId,
            @PathVariable Long achievementId,
            @RequestParam(required = false) String platform) {
        try {
            Map<String, Object> result = socialAndIncentiveService.shareAchievement(userId, achievementId, platform);
            return ResponseEntity.ok(result);
        } catch (IllegalArgumentException e) {
            log.warn("分享成就失败: {}", e.getMessage());
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }

    /**
     * 获取分享详情（公开访问）
     */
    @GetMapping("/share/detail")
    public ResponseEntity<?> getShareDetail(@RequestParam String url) {
        log.info("获取分享详情，URL: {}", url);
        Map<String, Object> result = socialAndIncentiveService.getShareDetail(url);
        if ((Boolean) result.get("success")) {
            return ResponseEntity.ok(result);
        } else {
            return ResponseEntity.notFound().build();
        }
    }

    /**
     * 点赞分享
     */
    @PostMapping("/share/{shareId}/like")
    public ResponseEntity<?> likeShare(@PathVariable Long shareId) {
        try {
            socialAndIncentiveService.likeShare(shareId);
            Map<String, Object> result = new HashMap<>();
            result.put("success", true);
            result.put("message", "点赞成功");
            return ResponseEntity.ok(result);
        } catch (IllegalArgumentException e) {
            log.warn("点赞失败: {}", e.getMessage());
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }

    /**
     * 获取用户分享列表
     */
    @GetMapping("/user/{userId}/shares")
    public ResponseEntity<?> getUserShares(@PathVariable Long userId) {
        List<ShareRecord> shares = socialAndIncentiveService.getUserShares(userId);
        return ResponseEntity.ok(shares);
    }
}
