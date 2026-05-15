package com.hxx.gym.diet.service;

import com.hxx.gym.diet.entity.DietPreference;

public interface DietPreferenceService {
    void savePreference(DietPreference preference);
    DietPreference getPreferenceByUserId(Long userId);
    DietPreference getPreferenceById(Long id);
    void updatePreference(DietPreference preference);
    void deletePreference(Long id);
}
