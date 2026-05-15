package com.hxx.gym.training.service.impl;

import com.hxx.gym.training.entity.User;
import com.hxx.gym.training.mapper.UserMapper;
import com.hxx.gym.training.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class UserServiceImpl implements UserService {

    @Autowired
    private UserMapper userMapper;

    @Override
    public List<User> searchUsersByUsername(String username) {
        return userMapper.searchUsersByUsername(username);
    }

    @Override
    public User getUserById(Integer id) {
        return userMapper.selectById(id);
    }

    @Override
    public List<User> getUsers() {
        return userMapper.selectList(null);
    }
}
