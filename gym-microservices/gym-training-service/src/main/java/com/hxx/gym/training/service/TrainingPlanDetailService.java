package com.hxx.gym.training.service;

import com.hxx.gym.training.entity.TrainingPlanDetail;
import java.util.List;

public interface TrainingPlanDetailService {
    void addDetail(TrainingPlanDetail detail);
    void addDetails(List<TrainingPlanDetail> details);
    List<TrainingPlanDetail> getDetailsByPlanId(Long planId);
    List<TrainingPlanDetail> getDetailsByPlanIdAndDayNumber(Long planId, Integer dayOfWeek);
    TrainingPlanDetail getDetailById(Long id);
    void updateDetail(TrainingPlanDetail detail);
    void deleteDetail(Long id);
    void deleteDetailsByPlanId(Long planId);
}
