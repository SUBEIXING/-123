package com.hxx.gym.diet.controller;

import com.hxx.gym.common.result.Result;
import com.hxx.gym.diet.entity.DietaryRecord;
import com.hxx.gym.diet.service.DietaryRecordService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/diet/record")
public class DietaryRecordController {

    @Autowired
    private DietaryRecordService dietaryRecordService;

    @PostMapping
    public Result<String> addRecord(@RequestBody DietaryRecord record) {
        dietaryRecordService.addRecord(record);
        return Result.success("添加成功");
    }

    @GetMapping("/user/{userId}")
    public Result<List<DietaryRecord>> getRecordsByUser(@PathVariable Long userId) {
        List<DietaryRecord> list = dietaryRecordService.getRecordsByUser(userId);
        return Result.success(list);
    }

    @GetMapping("/user/{userId}/date/{date}")
    public Result<List<DietaryRecord>> getRecordsByDate(
            @PathVariable Long userId,
            @PathVariable String date) {
        List<DietaryRecord> list = dietaryRecordService.getRecordsByDate(userId, date);
        return Result.success(list);
    }

    @GetMapping("/{id}")
    public Result<DietaryRecord> getRecordById(@PathVariable Long id) {
        DietaryRecord record = dietaryRecordService.getRecordById(id);
        return Result.success(record);
    }

    @PutMapping
    public Result<String> updateRecord(@RequestBody DietaryRecord record) {
        dietaryRecordService.updateRecord(record);
        return Result.success("更新成功");
    }

    @DeleteMapping("/{id}")
    public Result<String> deleteRecord(@PathVariable Long id) {
        dietaryRecordService.deleteRecord(id);
        return Result.success("删除成功");
    }
}
