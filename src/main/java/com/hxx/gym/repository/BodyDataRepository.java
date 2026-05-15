package com.hxx.gym.repository;

import com.hxx.gym.entity.BodyData;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Date;
import java.util.List;

@Repository
public interface BodyDataRepository extends JpaRepository<BodyData, Long> {
    List<BodyData> findByUserIdOrderByCreateTimeDesc(Long userId);
    BodyData findTopByUserIdOrderByCreateTimeDesc(Long userId);
    BodyData findTopByUserIdAndCreateTimeBeforeOrderByCreateTimeDesc(Long userId, Date date);
    Long countByUserId(Long userId);
    List<BodyData> findByUserIdAndCreateTimeBetweenOrderByCreateTimeAsc(Long userId, Date startDate, Date endDate);
}