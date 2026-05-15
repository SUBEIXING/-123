package com.hxx.gym.repository;

import com.hxx.gym.entity.DietaryRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Date;
import java.util.List;

@Repository
public interface DietaryRecordRepository extends JpaRepository<DietaryRecord, Long> {
    // 根据用户ID和日期范围查询饮食记录
    List<DietaryRecord> findByUserIdAndRecordDateBetween(Long userId, Date startDate, Date endDate);
    
    // 根据用户ID和日期查询饮食记录
    List<DietaryRecord> findByUserIdAndRecordDate(Long userId, Date recordDate);
    
    // 根据用户ID查询所有饮食记录，按日期降序排序
    List<DietaryRecord> findByUserIdOrderByRecordDateDesc(Long userId);
}