package com.hxx.gym.training.controller;

import com.hxx.gym.common.result.Result;
import com.hxx.gym.training.entity.User;
import com.hxx.gym.training.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/users")
public class UserController {

    @Autowired
    private UserService userService;

    // 搜索用户
    @GetMapping("/search")
    public Result searchUsers(@RequestParam String username) {
        List<User> users = userService.searchUsersByUsername(username);
        return Result.success(users);
    }

    // 获取用户信息
    @GetMapping("/{id}")
    public Result getUserById(@RequestParam Integer id) {
        User user = userService.getUserById(id);
        return Result.success(user);
    }

    // 获取用户列表
    @GetMapping
    public Result getUsers() {
        List<User> users = userService.getUsers();
        return Result.success(users);
    }
}
