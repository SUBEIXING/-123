package com.hxx.gym.user.controller;

import com.hxx.gym.common.result.Result;
import com.hxx.gym.user.entity.User;
import com.hxx.gym.user.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/user")
public class UserController {

    @Autowired
    private UserService userService;

    @GetMapping("/{id}")
    public Result<User> getUserById(@PathVariable Long id) {
        User user = userService.getUserById(id);
        return Result.success(user);
    }

    @GetMapping("/students/by-trainer/{trainerId}")
    public Result<List<Long>> getStudentIdsByTrainerId(@PathVariable Long trainerId) {
        List<User> students = userService.getStudentsByTrainerId(trainerId, null, null);
        List<Long> studentIds = students.stream().map(User::getId).collect(Collectors.toList());
        return Result.success(studentIds);
    }

    @PutMapping
    public Result<String> updateUser(@RequestBody User user) {
        userService.updateUser(user);
        return Result.success("更新成功");
    }

    @DeleteMapping("/{id}")
    public Result<String> deleteUser(@PathVariable Long id) {
        userService.deleteUser(id);
        return Result.success("删除成功");
    }
}
