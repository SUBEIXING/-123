package com.hxx.gym.training.service.impl;

import com.hxx.gym.training.entity.TrainingPlanDetail;
import com.hxx.gym.training.mapper.TrainingPlanDetailMapper;
import com.hxx.gym.training.service.TrainingPlanDetailService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

@Service
public class TrainingPlanDetailServiceImpl implements TrainingPlanDetailService {

    @Autowired
    private TrainingPlanDetailMapper detailMapper;

    @Override
    public void addDetail(TrainingPlanDetail detail) {
        detail.setCreateTime(new Date());
        detailMapper.insert(detail);
    }

    @Override
    public void addDetails(List<TrainingPlanDetail> details) {
        for (TrainingPlanDetail detail : details) {
            addDetail(detail);
        }
    }

    @Override
    public List<TrainingPlanDetail> getDetailsByPlanId(Long planId) {
        return detailMapper.findByPlanId(planId);
    }

    @Override
    public List<TrainingPlanDetail> getDetailsByPlanIdAndDayNumber(Long planId, Integer dayOfWeek) {
        return detailMapper.findByPlanIdAndDayNumber(planId, dayOfWeek);
    }

    @Override
    public TrainingPlanDetail getDetailById(Long id) {
        return detailMapper.selectById(id);
    }

    @Override
    public void updateDetail(TrainingPlanDetail detail) {
        detailMapper.updateById(detail);
    }

    @Override
    public void deleteDetail(Long id) {
        detailMapper.deleteById(id);
    }

    @Override
    public void deleteDetailsByPlanId(Long planId) {
        detailMapper.deleteByPlanId(planId);
    }
}
