package com.hxx.gym.service;

import com.hxx.gym.entity.LoginResponse;
import com.hxx.gym.entity.User;
import com.hxx.gym.repository.UserRepository;
import com.hxx.gym.security.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

@Service
public class AuthService {
    
    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private PasswordEncoder passwordEncoder;
    
    @Autowired
    private AuthenticationManager authenticationManager;
    
    @Autowired
    private UserDetailsService userDetailsService;
    
    @Autowired
    private JwtUtil jwtUtil;
    
    // 用户注册
    public User register(User user) {
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        user.setRole("USER");
        user.setCreateTime(new Date());
        user.setUpdateTime(new Date());
        return userRepository.save(user);
    }
    
    // 用户登录
    public LoginResponse login(String username, String password) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(username, password)
        );
        
        final UserDetails userDetails = userDetailsService.loadUserByUsername(username);
        String token = jwtUtil.generateToken(userDetails);
        User user = userRepository.findByUsername(username);
        return new LoginResponse(token, user);
    }
    
    // 密码重置
    public User resetPassword(String email, String newPassword) {
        User user = userRepository.findByEmail(email);
        if (user != null) {
            user.setPassword(passwordEncoder.encode(newPassword));
            user.setUpdateTime(new Date());
            return userRepository.save(user);
        }
        return null;
    }
    
    // 根据用户名查找用户
    public User findByUsername(String username) {
        return userRepository.findByUsername(username);
    }
    
    // 更新用户信息
    public User updateUser(User user) {
        user.setUpdateTime(new Date());
        return userRepository.save(user);
    }
    
    // 获取所有教练
    public List<User> getTrainers() {
        return userRepository.findByRole("TRAINER");
    }
    
    // 提交教练申请
    public User submitCoachApplication(User user, String reason) {
        user.setCoachApplicationStatus("PENDING");
        user.setCoachApplicationTime(new Date());
        user.setCoachApplicationReason(reason);
        user.setUpdateTime(new Date());
        return userRepository.save(user);
    }
    
    // 处理教练申请
    public User processCoachApplication(Long userId, String status) {
        User user = userRepository.findById(userId).orElse(null);
        if (user == null) {
            return null;
        }
        
        user.setCoachApplicationStatus(status);
        user.setUpdateTime(new Date());
        
        // 如果批准，将角色改为教练
        if ("APPROVED".equals(status)) {
            user.setRole("TRAINER");
        }
        
        return userRepository.save(user);
    }
    
    // 获取教练申请列表
    public List<User> getCoachApplications(String status) {
        return userRepository.findByCoachApplicationStatus(status);
    }
    
    // 获取所有教练申请
    public List<User> getAllCoachApplications() {
        return userRepository.findAll();
    }
    
    // 获取用户的教练申请状态
    public User getCoachApplicationStatus(Long userId) {
        return userRepository.findById(userId).orElse(null);
    }
}