package com.hxx.gym.repository;

import com.hxx.gym.entity.DietaryAdvice;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface DietaryAdviceRepository extends JpaRepository<DietaryAdvice, Long> {
    DietaryAdvice findTopByUserIdOrderByCreateTimeDesc(Long userId);
    Long countByUserId(Long userId);
}