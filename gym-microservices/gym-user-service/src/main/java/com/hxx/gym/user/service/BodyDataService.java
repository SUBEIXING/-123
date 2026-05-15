package com.hxx.gym.user.service;

import com.hxx.gym.user.entity.BodyData;
import java.util.List;

public interface BodyDataService {
    void addBodyData(BodyData bodyData);
    List<BodyData> getBodyDataList(Long userId);
    BodyData getLatestBodyData(Long userId);
    void deleteBodyData(Long id, Long userId);
}
