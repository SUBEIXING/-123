package com.hxx.gym.service;

import com.hxx.gym.entity.DietaryPreference;
import com.hxx.gym.repository.DietaryPreferenceRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;

@Service
public class DietaryPreferenceService {
    
    @Autowired
    private DietaryPreferenceRepository dietaryPreferenceRepository;
    
    // 保存或更新饮食偏好
    public DietaryPreference saveDietaryPreference(DietaryPreference preference) {
        preference.setUpdateTime(new Date());
        if (preference.getId() == null) {
            preference.setCreateTime(new Date());
        }
        return dietaryPreferenceRepository.save(preference);
    }
    
    // 根据用户ID获取饮食偏好
    public DietaryPreference getDietaryPreferenceByUserId(Long userId) {
        return dietaryPreferenceRepository.findByUserId(userId);
    }
    
    // 删除饮食偏好
    public void deleteDietaryPreference(Long id) {
        dietaryPreferenceRepository.deleteById(id);
    }
}