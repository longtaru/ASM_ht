package com.perfumeshop.repository;

import com.perfumeshop.entity.PromotionCode;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface PromotionCodeRepository extends JpaRepository<PromotionCode, Long> {
    PromotionCode findByCode(String code);
    List<PromotionCode> findByStartTimeLessThanEqualAndEndTimeGreaterThanEqualAndUsageLimitGreaterThan(
        LocalDateTime endTime, LocalDateTime startTime, Integer usageLimit);
} 