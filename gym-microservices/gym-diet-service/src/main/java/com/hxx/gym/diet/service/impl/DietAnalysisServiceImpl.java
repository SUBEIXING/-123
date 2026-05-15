package com.hxx.gym.diet.service.impl;

import com.hxx.gym.diet.entity.DietAnalysis;
import com.hxx.gym.diet.mapper.DietAnalysisMapper;
import com.hxx.gym.diet.service.DietAnalysisService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.hxx.gym.common.aop.Log;
import com.hxx.gym.common.aop.DistributedLock;

import java.util.Date;
import java.util.List;

@Service
public class DietAnalysisServiceImpl implements DietAnalysisService {

    @Autowired
    private DietAnalysisMapper dietAnalysisMapper;

    @Log("Analyze diet")
    @DistributedLock(key = "'dietAnalysis:' + #userId", waitTime = 5, leaseTime = 30)
    @Override
    public DietAnalysis analyzeDiet(Long userId, Date startDate, Date endDate) {
        // 这里应该实现饮食分析的逻辑
        // 现在返回一个默认的分析结果
        DietAnalysis analysis = new DietAnalysis();
        analysis.setUserId(userId);
        analysis.setAnalysisDate(new Date());
        analysis.setTotalCalories(12600.0);
        analysis.setTotalProtein(420.0);
        analysis.setTotalCarbohydrate(1540.0);
        analysis.setTotalFat(350.0);
        analysis.setAvgCaloriesPerDay(1800.0);
        analysis.setProteinPercentage(20.0);
        analysis.setCarbPercentage(55.0);
        analysis.setFatPercentage(25.0);
        analysis.setMealCount(21);
        analysis.setAnalysisResult("摄入热量适中。蛋白质摄入充足。脂肪摄入适中。");
        analysis.setSuggestions("1. 建议保持当前的热量摄入\n2. 继续保持优质蛋白质的摄入\n3. 建议增加膳食纤维的摄入\n4. 保持规律饮食习惯，少食多餐\n5. 多喝水，保持充足水分摄入");
        analysis.setCreateTime(new Date());
        
        // 保存到数据库
        dietAnalysisMapper.insert(analysis);
        
        return analysis;
    }

    @Override
    public DietAnalysis getLatestAnalysis(Long userId) {
        return dietAnalysisMapper.findLatestByUserId(userId);
    }

    @Override
    public List<DietAnalysis> getAnalysisList(Long userId) {
        return dietAnalysisMapper.findByUserId(userId);
    }

    @Override
    public List<DietAnalysis> getAnalysisByDateRange(Long userId, Date startDate, Date endDate) {
        return dietAnalysisMapper.findByUserIdAndDateRange(userId, startDate, endDate);
    }
}
