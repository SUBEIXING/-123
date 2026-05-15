package com.hxx.gym.user.controller;

import com.hxx.gym.common.result.Result;
import com.hxx.gym.user.entity.BodyData;
import com.hxx.gym.user.entity.User;
import com.hxx.gym.user.service.BodyDataService;
import com.hxx.gym.user.service.UserService;
import com.hxx.gym.common.util.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import com.hxx.gym.common.aop.Log;

@RestController
@RequestMapping("/body-data")
public class BodyDataController {

    @Autowired
    private BodyDataService bodyDataService;

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private UserService userService;

    private Long getCurrentUserId(@RequestHeader("Authorization") String token) {
        if (token != null && token.startsWith("Bearer ")) {
            token = token.substring(7);
        }
        return jwtUtil.getUserIdFromToken(token);
    }

    private boolean canAccessUserData(Long currentUserId, Long targetUserId) {
        if (currentUserId.equals(targetUserId)) {
            return true;
        }
        User currentUser = userService.getUserById(currentUserId);
        if (currentUser != null && "TRAINER".equals(currentUser.getRole())) {
            List<User> students = userService.getStudentsByTrainerId(currentUserId, null, null);
            return students.stream().anyMatch(s -> s.getId().equals(targetUserId));
        }
        if (currentUser != null && "ADMIN".equals(currentUser.getRole())) {
            return true;
        }
        return false;
    }

    @Log("Add body data")
    @PostMapping
    public Result<String> addBodyData(@RequestBody BodyData bodyData, @RequestHeader("Authorization") String token) {
        Long currentUserId = getCurrentUserId(token);
        if (!canAccessUserData(currentUserId, bodyData.getUserId())) {
            return Result.error("无权添加其他用户的身体数据");
        }
        bodyDataService.addBodyData(bodyData);
        return Result.success("添加成功");
    }

    @GetMapping("/user/{userId}")
    public Result<List<BodyData>> getBodyDataList(@PathVariable Long userId, @RequestHeader("Authorization") String token) {
        Long currentUserId = getCurrentUserId(token);
        if (!canAccessUserData(currentUserId, userId)) {
            return Result.error("无权查看其他用户的身体数据");
        }
        List<BodyData> list = bodyDataService.getBodyDataList(userId);
        return Result.success(list);
    }

    @GetMapping("/user/{userId}/latest")
    public Result<BodyData> getLatestBodyData(@PathVariable Long userId) {
        BodyData data = bodyDataService.getLatestBodyData(userId);
        return Result.success(data);
    }

    @DeleteMapping("/{id}")
    public Result<String> deleteBodyData(@PathVariable Long id, @RequestHeader("Authorization") String token) {
        Long currentUserId = getCurrentUserId(token);
        try {
            bodyDataService.deleteBodyData(id, currentUserId);
            return Result.success("删除成功");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
}
