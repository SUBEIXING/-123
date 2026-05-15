package com.hxx.gym.service;

import com.hxx.gym.entity.BodyData;
import com.hxx.gym.repository.BodyDataRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

@Service
public class BodyDataService {
    
    @Autowired
    private BodyDataRepository bodyDataRepository;
    
    // 录入身体数据
    public BodyData createBodyData(BodyData bodyData) {
        bodyData.setCreateTime(new Date());
        bodyData.setUpdateTime(new Date());
        return bodyDataRepository.save(bodyData);
    }
    
    // 获取用户身体数据列表
    public List<BodyData> getBodyDataByUserId(Long userId) {
        return bodyDataRepository.findByUserIdOrderByCreateTimeDesc(userId);
    }
    
    // 更新身体数据
    public BodyData updateBodyData(BodyData bodyData) {
        bodyData.setUpdateTime(new Date());
        return bodyDataRepository.save(bodyData);
    }
}