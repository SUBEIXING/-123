package com.hxx.gym.training.service;

import com.hxx.gym.training.entity.User;

import java.util.List;

public interface UserService {

    // 搜索用户
    List<User> searchUsersByUsername(String username);

    // 根据ID获取用户
    User getUserById(Integer id);

    // 获取所有用户
    List<User> getUsers();
}
