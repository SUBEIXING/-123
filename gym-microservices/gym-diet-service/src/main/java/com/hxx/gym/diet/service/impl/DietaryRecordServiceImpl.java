package com.hxx.gym.diet.service.impl;

import com.hxx.gym.diet.entity.DietaryRecord;
import com.hxx.gym.diet.mapper.DietaryRecordMapper;
import com.hxx.gym.diet.service.DietaryRecordService;
import com.hxx.gym.common.aop.Log;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

@Service
public class DietaryRecordServiceImpl implements DietaryRecordService {

    @Autowired
    private DietaryRecordMapper dietaryRecordMapper;

    @Log("Add diet record")
    @Override
    public void addRecord(DietaryRecord record) {
        record.setCreateTime(new Date());
        record.setUpdateTime(new Date());
        dietaryRecordMapper.insert(record);
    }

    @Override
    public List<DietaryRecord> getRecordsByUser(Long userId) {
        return dietaryRecordMapper.findByUserId(userId);
    }

    @Override
    public List<DietaryRecord> getRecordsByDate(Long userId, String date) {
        return dietaryRecordMapper.findByUserIdAndDate(userId, date);
    }

    @Override
    public DietaryRecord getRecordById(Long id) {
        return dietaryRecordMapper.selectById(id);
    }

    @Log("Update diet record")
    @Override
    public void updateRecord(DietaryRecord record) {
        record.setUpdateTime(new Date());
        dietaryRecordMapper.updateById(record);
    }

    @Log("Delete diet record")
    @Override
    public void deleteRecord(Long id) {
        dietaryRecordMapper.deleteById(id);
    }
}
