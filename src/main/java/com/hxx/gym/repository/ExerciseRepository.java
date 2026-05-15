package com.hxx.gym.repository;

import com.hxx.gym.entity.Exercise;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ExerciseRepository extends JpaRepository<Exercise, Long> {
    // 根据肌肉群获取训练动作（返回列表）
    List<Exercise> findByMuscleGroup(String muscleGroup);
    
    // 根据肌肉群获取训练动作（支持分页）
    Page<Exercise> findByMuscleGroup(String muscleGroup, Pageable pageable);
}