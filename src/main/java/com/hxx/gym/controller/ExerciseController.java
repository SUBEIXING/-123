package com.hxx.gym.controller;

import com.hxx.gym.entity.Exercise;
import com.hxx.gym.entity.User;
import com.hxx.gym.repository.ExerciseRepository;
import com.hxx.gym.service.AuthService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.Date;
import java.util.List;

@RestController
@RequestMapping("/exercises")
public class ExerciseController {
    
    @Autowired
    private ExerciseRepository exerciseRepository;
    
    @Autowired
    private AuthService authService;
    
    // 获取当前登录用户
    private User getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();
        return authService.findByUsername(username);
    }
    
    // 获取所有训练动作
    @GetMapping
    public ResponseEntity<List<Exercise>> getAllExercises() {
        return ResponseEntity.ok(exerciseRepository.findAll());
    }
    
    // 创建新的训练动作
    @PostMapping
    public ResponseEntity<Exercise> createExercise(@RequestBody Exercise exercise) {
        exercise.setCreateTime(new Date());
        return ResponseEntity.ok(exerciseRepository.save(exercise));
    }
    
    // 根据肌肉群获取训练动作
    @GetMapping("/by-muscle-group")
    public ResponseEntity<List<Exercise>> getExercisesByMuscleGroup(
            @RequestParam String muscleGroup) {
        return ResponseEntity.ok(exerciseRepository.findByMuscleGroup(muscleGroup));
    }
    
    // 根据ID获取单个训练动作
    @GetMapping("/{id}")
    public ResponseEntity<Exercise> getExerciseById(@PathVariable Long id) {
        return exerciseRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
}