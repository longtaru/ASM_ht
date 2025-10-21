package com.perfumeshop.service;

import com.perfumeshop.entity.PromotionCode;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;

public interface PromotionCodeService {
    List<PromotionCode> findAll();
    Optional<PromotionCode> findById(Long id);
    PromotionCode save(PromotionCode promotionCode);
    void deleteById(Long id);
    PromotionCode findByCode(String code);
    Page<PromotionCode> findAll(PageRequest pageRequest);
    List<PromotionCode> findActivePromotionsInCurrentMonth();
} 