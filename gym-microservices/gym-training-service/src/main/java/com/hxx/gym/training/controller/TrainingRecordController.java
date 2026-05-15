package com.hxx.gym.training.controller;

import com.hxx.gym.common.result.Result;
import com.hxx.gym.training.entity.TrainingRecord;
import com.hxx.gym.training.service.TrainingRecordService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/training/record")
public class TrainingRecordController {

    @Autowired
    private TrainingRecordService trainingRecordService;

    @PostMapping
    public Result<String> addRecord(@RequestBody TrainingRecord record) {
        trainingRecordService.addRecord(record);
        return Result.success("添加成功");
    }

    @GetMapping("/user/{userId}")
    public Result<List<TrainingRecord>> getRecordsByUser(@PathVariable Long userId) {
        List<TrainingRecord> list = trainingRecordService.getRecordsByUser(userId);
        return Result.success(list);
    }

    @GetMapping("/user/{userId}/date/{date}")
    public Result<List<TrainingRecord>> getRecordsByDate(
            @PathVariable Long userId,
            @PathVariable String date) {
        List<TrainingRecord> list = trainingRecordService.getRecordsByDate(userId, date);
        return Result.success(list);
    }

    @GetMapping("/{id}")
    public Result<TrainingRecord> getRecordById(@PathVariable Long id) {
        TrainingRecord record = trainingRecordService.getRecordById(id);
        return Result.success(record);
    }

    @PutMapping
    public Result<String> updateRecord(@RequestBody TrainingRecord record) {
        // 数据隔离验证：确保只能更新自己的记录
        TrainingRecord existingRecord = trainingRecordService.getRecordById(record.getId());
        if (existingRecord == null) {
            return Result.error("记录不存在");
        }
        if (!existingRecord.getUserId().equals(record.getUserId())) {
            return Result.error("无权更新此记录");
        }
        trainingRecordService.updateRecord(record);
        return Result.success("更新成功");
    }

    @DeleteMapping("/{id}")
    public Result<String> deleteRecord(@PathVariable Long id, @RequestParam Long userId) {
        // 数据隔离验证：确保只能删除自己的记录
        TrainingRecord existingRecord = trainingRecordService.getRecordById(id);
        if (existingRecord == null) {
            return Result.error("记录不存在");
        }
        if (!existingRecord.getUserId().equals(userId)) {
            return Result.error("无权删除此记录");
        }
        trainingRecordService.deleteRecord(id);
        return Result.success("删除成功");
    }

    @GetMapping("/list")
    public Result<List<TrainingRecord>> getAllRecords() {
        List<TrainingRecord> list = trainingRecordService.getAllRecords();
        return Result.success(list);
    }
}
