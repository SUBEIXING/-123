package com.hxx.gym.controller;

import com.hxx.gym.entity.User;
import com.hxx.gym.repository.UserRepository;
import com.hxx.gym.service.AuthService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/students")
public class StudentController {
    
    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private AuthService authService;
    
    // 获取当前登录用户
    private User getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();
        return authService.findByUsername(username);
    }
    
    // 查询当前教练的所有学员
    @GetMapping
    public ResponseEntity<List<User>> getStudents(
            @RequestParam(required = false) String username,
            @RequestParam(required = false) String phone) {
        User currentUser = getCurrentUser();
        List<User> students;
        
        if (username != null && !username.isEmpty()) {
            // 根据用户名查询
            students = userRepository.findByTrainerIdAndUsernameContaining(currentUser.getId(), username);
        } else if (phone != null && !phone.isEmpty()) {
            // 根据手机号查询
            students = userRepository.findByTrainerIdAndPhoneContaining(currentUser.getId(), phone);
        } else {
            // 查询所有学员
            students = userRepository.findByTrainerId(currentUser.getId());
        }
        
        return ResponseEntity.ok(students);
    }
    
    // 根据学员ID查询详情
    @GetMapping("/{id}")
    public ResponseEntity<User> getStudentById(@PathVariable Long id) {
        User currentUser = getCurrentUser();
        User student = userRepository.findById(id).orElse(null);
        
        // 检查该学员是否属于当前教练
        if (student == null || !currentUser.getId().equals(student.getTrainerId())) {
            return ResponseEntity.notFound().build();
        }
        
        return ResponseEntity.ok(student);
    }
    
    // 更新学员信息
    @PutMapping("/{id}")
    public ResponseEntity<User> updateStudent(@PathVariable Long id, @RequestBody User student) {
        User currentUser = getCurrentUser();
        User existingStudent = userRepository.findById(id).orElse(null);
        
        // 检查该学员是否属于当前教练
        if (existingStudent == null || !currentUser.getId().equals(existingStudent.getTrainerId())) {
            return ResponseEntity.notFound().build();
        }
        
        // 更新学员信息
        existingStudent.setUsername(student.getUsername());
        existingStudent.setPhone(student.getPhone());
        existingStudent.setEmail(student.getEmail());
        
        return ResponseEntity.ok(userRepository.save(existingStudent));
    }
}