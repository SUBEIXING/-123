package com.hxx.gym.training.service;

import com.hxx.gym.training.entity.TrainingRecord;
import java.util.List;

public interface TrainingRecordService {
    void addRecord(TrainingRecord record);
    List<TrainingRecord> getRecordsByUser(Long userId);
    List<TrainingRecord> getRecordsByDate(Long userId, String date);
    TrainingRecord getRecordById(Long id);
    void updateRecord(TrainingRecord record);
    void deleteRecord(Long id);
    List<TrainingRecord> getAllRecords();
}
