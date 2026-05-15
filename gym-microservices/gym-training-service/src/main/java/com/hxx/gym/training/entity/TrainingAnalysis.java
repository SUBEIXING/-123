package com.hxx.gym.training.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.util.Date;

@TableName("training_analysis")
public class TrainingAnalysis {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long userId;
    private Date analysisDate;
    private Integer totalTrainingDays;
    private Integer totalDuration;
    private Double avgCompletionRate;
    private Integer totalExercises;
    private String mostTrainedMuscle;
    private Double weightProgress;
    private String analysisResult;
    private String suggestions;
    private Date createTime;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public Date getAnalysisDate() {
        return analysisDate;
    }

    public void setAnalysisDate(Date analysisDate) {
        this.analysisDate = analysisDate;
    }

    public Integer getTotalTrainingDays() {
        return totalTrainingDays;
    }

    public void setTotalTrainingDays(Integer totalTrainingDays) {
        this.totalTrainingDays = totalTrainingDays;
    }

    public Integer getTotalDuration() {
        return totalDuration;
    }

    public void setTotalDuration(Integer totalDuration) {
        this.totalDuration = totalDuration;
    }

    public Double getAvgCompletionRate() {
        return avgCompletionRate;
    }

    public void setAvgCompletionRate(Double avgCompletionRate) {
        this.avgCompletionRate = avgCompletionRate;
    }

    public Integer getTotalExercises() {
        return totalExercises;
    }

    public void setTotalExercises(Integer totalExercises) {
        this.totalExercises = totalExercises;
    }

    public String getMostTrainedMuscle() {
        return mostTrainedMuscle;
    }

    public void setMostTrainedMuscle(String mostTrainedMuscle) {
        this.mostTrainedMuscle = mostTrainedMuscle;
    }

    public Double getWeightProgress() {
        return weightProgress;
    }

    public void setWeightProgress(Double weightProgress) {
        this.weightProgress = weightProgress;
    }

    public String getAnalysisResult() {
        return analysisResult;
    }

    public void setAnalysisResult(String analysisResult) {
        this.analysisResult = analysisResult;
    }

    public String getSuggestions() {
        return suggestions;
    }

    public void setSuggestions(String suggestions) {
        this.suggestions = suggestions;
    }

    public Date getCreateTime() {
        return createTime;
    }

    public void setCreateTime(Date createTime) {
        this.createTime = createTime;
    }
}
