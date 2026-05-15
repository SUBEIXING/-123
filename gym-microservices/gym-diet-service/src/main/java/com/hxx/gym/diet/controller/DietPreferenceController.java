package com.hxx.gym.diet.controller;

import com.hxx.gym.common.result.Result;
import com.hxx.gym.diet.entity.DietPreference;
import com.hxx.gym.diet.service.DietPreferenceService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/preference")
public class DietPreferenceController {

    @Autowired
    private DietPreferenceService dietPreferenceService;

    @PostMapping
    public Result<String> savePreference(@RequestBody DietPreference preference) {
        dietPreferenceService.savePreference(preference);
        return Result.success("保存成功");
    }

    @GetMapping("/user/{userId}")
    public Result<DietPreference> getPreferenceByUser(@PathVariable Long userId) {
        DietPreference preference = dietPreferenceService.getPreferenceByUserId(userId);
        return Result.success(preference);
    }

    @PutMapping
    public Result<String> updatePreference(@RequestBody DietPreference preference) {
        dietPreferenceService.updatePreference(preference);
        return Result.success("更新成功");
    }

    @DeleteMapping("/{id}")
    public Result<String> deletePreference(@PathVariable Long id) {
        dietPreferenceService.deletePreference(id);
        return Result.success("删除成功");
    }
}
