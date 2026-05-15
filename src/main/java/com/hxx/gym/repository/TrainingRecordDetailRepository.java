package com.hxx.gym.repository;

import com.hxx.gym.entity.TrainingRecordDetail;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TrainingRecordDetailRepository extends JpaRepository<TrainingRecordDetail, Long> {
    List<TrainingRecordDetail> findByRecordId(Long recordId);
    List<TrainingRecordDetail> findByRecordIdIn(List<Long> recordIds);
}