package com.hxx.gym.repository;

import com.hxx.gym.entity.DietaryPreference;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface DietaryPreferenceRepository extends JpaRepository<DietaryPreference, Long> {
    // 根据用户ID获取饮食偏好
    DietaryPreference findByUserId(Long userId);
}