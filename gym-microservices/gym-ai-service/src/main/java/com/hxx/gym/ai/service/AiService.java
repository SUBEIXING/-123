package com.hxx.gym.ai.service;

import java.util.Map;

public interface AiService {
    Map<String, Object> chat(Map<String, Object> request);
    Map<String, Object> getFitnessAdvice(Map<String, Object> request);
    Map<String, Object> getDietAdvice(Map<String, Object> request);
}
