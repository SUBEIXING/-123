package com.hxx.gym.diet.service;

import com.hxx.gym.diet.entity.DietAnalysis;
import java.util.Date;
import java.util.List;

public interface DietAnalysisService {
    DietAnalysis analyzeDiet(Long userId, Date startDate, Date endDate);
    DietAnalysis getLatestAnalysis(Long userId);
    List<DietAnalysis> getAnalysisList(Long userId);
    List<DietAnalysis> getAnalysisByDateRange(Long userId, Date startDate, Date endDate);
}
