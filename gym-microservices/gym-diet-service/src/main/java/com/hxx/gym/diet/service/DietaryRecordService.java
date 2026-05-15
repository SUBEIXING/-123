package com.hxx.gym.diet.service;

import com.hxx.gym.diet.entity.DietaryRecord;
import java.util.List;

public interface DietaryRecordService {
    void addRecord(DietaryRecord record);
    List<DietaryRecord> getRecordsByUser(Long userId);
    List<DietaryRecord> getRecordsByDate(Long userId, String date);
    DietaryRecord getRecordById(Long id);
    void updateRecord(DietaryRecord record);
    void deleteRecord(Long id);
}
