package com.hxx.gym.user.service.impl;

import com.hxx.gym.user.entity.User;
import com.hxx.gym.user.mapper.UserMapper;
import com.hxx.gym.user.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import com.hxx.gym.common.aop.DistributedLock;
import com.hxx.gym.common.aop.Log;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

@Service
public class UserServiceImpl implements UserService {

    @Autowired
    private UserMapper userMapper;
    
    private BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    @Log("User login")
    @Override
    public User login(String username, String password) {
        User user = userMapper.findByUsername(username);
        if (user != null && passwordEncoder.matches(password, user.getPassword())) {
            return user;
        }
        return null;
    }

    @Log("User register")
    @Override
    public void register(User user) {
        user.setCreateTime(new Date());
        user.setUpdateTime(new Date());
        // 对密码进行加密
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        userMapper.insert(user);
    }

    @Override
    public User getUserByUsername(String username) {
        return userMapper.findByUsername(username);
    }

    @Override
    public User getUserById(Long id) {
        return userMapper.selectById(id);
    }

    @Override
    public void updateUser(User user) {
        user.setUpdateTime(new Date());
        // 如果更新密码，需要重新加密
        if (user.getPassword() != null) {
            user.setPassword(passwordEncoder.encode(user.getPassword()));
        }
        userMapper.updateById(user);
    }

    @Override
    public void deleteUser(Long id) {
        userMapper.deleteById(id);
    }

    @Override
    public List<User> getTrainers() {
        return userMapper.findByRole("TRAINER");
    }

    @Override
    public User submitCoachApplication(Long userId, String reason) {
        User user = userMapper.selectById(userId);
        if (user != null) {
            user.setCoachApplicationStatus("PENDING");
            user.setCoachApplicationTime(new Date());
            user.setCoachApplicationReason(reason);
            user.setUpdateTime(new Date());
            userMapper.updateById(user);
        }
        return user;
    }

    @Log("Process coach application")
    @DistributedLock(key = "'coachApp:' + #userId", waitTime = 5, leaseTime = 30)
    @Override
    public User processCoachApplication(Long userId, String status) {
        User user = userMapper.selectById(userId);
        if (user != null) {
            user.setCoachApplicationStatus(status);
            user.setUpdateTime(new Date());
            if ("APPROVED".equals(status)) {
                user.setRole("TRAINER");
            }
            userMapper.updateById(user);
        }
        return user;
    }

    @Override
    public List<User> getCoachApplications(String status) {
        return userMapper.findByCoachApplicationStatus(status);
    }

    @Override
    public List<User> getAllCoachApplications() {
        return userMapper.selectList(null);
    }

    @Override
    public User submitRoleApplication(Long userId, String requestedRole, String reason) {
        User user = userMapper.selectById(userId);
        if (user != null) {
            user.setRoleApplicationStatus("PENDING");
            user.setRequestedRole(requestedRole);
            user.setRoleApplicationReason(reason);
            user.setRoleApplicationTime(new Date());
            user.setUpdateTime(new Date());
            userMapper.updateById(user);
        }
        return user;
    }

    @Override
    public User processRoleApplication(Long userId, String status) {
        User user = userMapper.selectById(userId);
        if (user != null) {
            user.setRoleApplicationStatus(status);
            user.setUpdateTime(new Date());
            if ("APPROVED".equals(status)) {
                user.setRole(user.getRequestedRole());
            }
            userMapper.updateById(user);
        }
        return user;
    }

    @Override
    public List<User> getRoleApplications(String status) {
        if (status != null && !status.isEmpty()) {
            return userMapper.findByRoleApplicationStatus(status);
        }
        return userMapper.selectList(null);
    }

    @Override
    public List<User> getAllRoleApplications() {
        return userMapper.selectList(null);
    }

    @Override
    public void updateTrainer(Long userId, Long trainerId) {
        User user = userMapper.selectById(userId);
        if (user != null) {
            user.setTrainerId(trainerId);
            user.setUpdateTime(new Date());
            userMapper.updateById(user);
        }
    }

    @Override
    public List<User> getStudentsByTrainerId(Long trainerId, String username, String phone) {
        if (username != null && !username.isEmpty()) {
            return userMapper.findByTrainerIdAndUsernameContaining(trainerId, username);
        } else if (phone != null && !phone.isEmpty()) {
            return userMapper.findByTrainerIdAndPhoneContaining(trainerId, phone);
        } else {
            return userMapper.findByTrainerId(trainerId);
        }
    }
}
