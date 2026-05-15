package com.hxx.gym.training.service;

import com.hxx.gym.training.entity.TrainingAnalysis;
import java.util.Date;
import java.util.List;

public interface TrainingAnalysisService {
    TrainingAnalysis analyzeTraining(Long userId, Date startDate, Date endDate);
    TrainingAnalysis getLatestAnalysis(Long userId);
    List<TrainingAnalysis> getAnalysisList(Long userId);
    List<TrainingAnalysis> getAnalysisByDateRange(Long userId, Date startDate, Date endDate);
}
