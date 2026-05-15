package com.hxx.gym.training.service.impl;

import com.hxx.gym.training.entity.TrainingRecord;
import com.hxx.gym.training.mapper.TrainingRecordMapper;
import com.hxx.gym.training.service.TrainingRecordService;
import com.hxx.gym.common.aop.Log;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

@Service
public class TrainingRecordServiceImpl implements TrainingRecordService {

    @Autowired
    private TrainingRecordMapper trainingRecordMapper;

    @Log("Add training record")
    @Override
    public void addRecord(TrainingRecord record) {
        record.setCreateTime(new Date());
        trainingRecordMapper.insert(record);
    }

    @Override
    public List<TrainingRecord> getRecordsByUser(Long userId) {
        return trainingRecordMapper.findByUserId(userId);
    }

    @Override
    public List<TrainingRecord> getRecordsByDate(Long userId, String date) {
        return trainingRecordMapper.findByUserIdAndDate(userId, date);
    }

    @Override
    public TrainingRecord getRecordById(Long id) {
        return trainingRecordMapper.selectById(id);
    }

    @Log("Update training record")
    @Override
    public void updateRecord(TrainingRecord record) {
        trainingRecordMapper.updateById(record);
    }

    @Log("Delete training record")
    @Override
    public void deleteRecord(Long id) {
        trainingRecordMapper.deleteById(id);
    }

    @Override
    public List<TrainingRecord> getAllRecords() {
        return trainingRecordMapper.selectList(null);
    }
}
