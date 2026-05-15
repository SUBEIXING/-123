package com.hxx.gym.diet.service;

import com.hxx.gym.diet.entity.DietaryAdvice;
import java.util.List;

public interface DietaryAdviceService {
    DietaryAdvice generateAdvice(DietaryAdvice advice);
    DietaryAdvice getLatestAdvice(Long userId);
    DietaryAdvice getAdviceById(Long id);
    void deleteAdvice(Long id);
    List<DietaryAdvice> getAdviceList(Long userId);
}
