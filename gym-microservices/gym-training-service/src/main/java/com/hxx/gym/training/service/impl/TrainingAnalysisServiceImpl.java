package com.hxx.gym.training.service.impl;

import com.hxx.gym.training.entity.TrainingAnalysis;
import com.hxx.gym.training.entity.TrainingRecord;
import com.hxx.gym.training.mapper.TrainingAnalysisMapper;
import com.hxx.gym.training.mapper.TrainingRecordMapper;
import com.hxx.gym.training.service.TrainingAnalysisService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import com.hxx.gym.common.aop.Log;

@Service
public class TrainingAnalysisServiceImpl implements TrainingAnalysisService {

    @Autowired
    private TrainingAnalysisMapper analysisMapper;

    @Autowired
    private TrainingRecordMapper recordMapper;

    @Log("Analyze training")
    @Override
    public TrainingAnalysis analyzeTraining(Long userId, Date startDate, Date endDate) {
        List<TrainingRecord> records = recordMapper.findByUserIdAndDateRange(userId, startDate, endDate);
        
        if (records == null || records.isEmpty()) {
            return null;
        }

        int totalDays = records.size();
        int totalDuration = 0;
        double totalCompletionRate = 0;
        Set<String> exerciseNames = new HashSet<>();
        Map<String, Integer> muscleCount = new HashMap<>();

        for (TrainingRecord record : records) {
            totalDuration += record.getDuration() != null ? record.getDuration() : 0;
            totalCompletionRate += record.getCompletionRate() != null ? record.getCompletionRate() : 0;
            
            if (record.getTrainingType() != null) {
                exerciseNames.add(record.getTrainingType());
            }
        }

        double avgCompletionRate = totalDays > 0 ? totalCompletionRate / totalDays : 0;

        String analysisResult = generateAnalysisResult(totalDays, avgCompletionRate, totalDuration);
        String suggestions = generateSuggestions(avgCompletionRate, totalDuration, totalDays);

        TrainingAnalysis analysis = new TrainingAnalysis();
        analysis.setUserId(userId);
        analysis.setAnalysisDate(new Date());
        analysis.setTotalTrainingDays(totalDays);
        analysis.setTotalDuration(totalDuration);
        analysis.setAvgCompletionRate(avgCompletionRate);
        analysis.setTotalExercises(exerciseNames.size());
        analysis.setAnalysisResult(analysisResult);
        analysis.setSuggestions(suggestions);
        analysis.setCreateTime(new Date());

        analysisMapper.insert(analysis);
        return analysis;
    }

    private String generateAnalysisResult(int totalDays, double avgCompletionRate, int totalDuration) {
        StringBuilder result = new StringBuilder();
        
        result.append("本期共训练").append(totalDays).append("天，");
        result.append("总时长").append(totalDuration).append("分钟，");
        result.append("平均完成率").append(String.format("%.1f", avgCompletionRate)).append("%。");
        
        if (avgCompletionRate >= 80) {
            result.append("训练表现优秀，继续保持！");
        } else if (avgCompletionRate >= 60) {
            result.append("训练表现良好，还有提升空间。");
        } else {
            result.append("训练完成率较低，建议调整训练计划。");
        }
        
        return result.toString();
    }

    private String generateSuggestions(double avgCompletionRate, int totalDuration, int totalDays) {
        StringBuilder suggestions = new StringBuilder();
        
        if (avgCompletionRate < 60) {
            suggestions.append("1. 建议适当降低训练强度，逐步提高完成率\n");
        } else if (avgCompletionRate > 95) {
            suggestions.append("1. 完成率很高，可以考虑适当增加训练强度\n");
        }

        if (totalDays < 3) {
            suggestions.append("2. 建议每周至少训练3次以保持效果\n");
        }

        if (totalDuration < 60) {
            suggestions.append("3. 建议单次训练时间至少60分钟\n");
        }

        suggestions.append("4. 训练后记得做好拉伸和放松\n");
        suggestions.append("5. 注意休息，保证充足睡眠");

        return suggestions.toString();
    }

    @Override
    public TrainingAnalysis getLatestAnalysis(Long userId) {
        return analysisMapper.findLatestByUserId(userId);
    }

    @Override
    public List<TrainingAnalysis> getAnalysisList(Long userId) {
        return analysisMapper.findByUserId(userId);
    }

    @Override
    public List<TrainingAnalysis> getAnalysisByDateRange(Long userId, Date startDate, Date endDate) {
        return analysisMapper.findByUserIdAndDateRange(userId, startDate, endDate);
    }
}
