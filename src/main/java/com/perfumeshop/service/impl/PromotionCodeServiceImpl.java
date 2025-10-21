package com.perfumeshop.service.impl;

import com.perfumeshop.entity.PromotionCode;
import com.perfumeshop.repository.PromotionCodeRepository;
import com.perfumeshop.service.PromotionCodeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class PromotionCodeServiceImpl implements PromotionCodeService {
    private final PromotionCodeRepository promotionCodeRepository;

    @Autowired
    public PromotionCodeServiceImpl(PromotionCodeRepository promotionCodeRepository) {
        this.promotionCodeRepository = promotionCodeRepository;
    }

    @Override
    public List<PromotionCode> findAll() {
        return promotionCodeRepository.findAll();
    }

    @Override
    public Optional<PromotionCode> findById(Long id) {
        return promotionCodeRepository.findById(id);
    }

    @Override
    public PromotionCode save(PromotionCode promotionCode) {
        return promotionCodeRepository.save(promotionCode);
    }

    @Override
    public void deleteById(Long id) {
        promotionCodeRepository.deleteById(id);
    }

    @Override
    public PromotionCode findByCode(String code) {
        return promotionCodeRepository.findByCode(code);
    }

    @Override
    public Page<PromotionCode> findAll(PageRequest pageRequest) {
        return promotionCodeRepository.findAll(pageRequest);
    }

    @Override
    public List<PromotionCode> findActivePromotionsInCurrentMonth() {
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime startOfMonth = now.withDayOfMonth(1).withHour(0).withMinute(0).withSecond(0).withNano(0);
        LocalDateTime endOfMonth = now.withDayOfMonth(now.toLocalDate().lengthOfMonth()).withHour(23).withMinute(59).withSecond(59).withNano(999999999);
        
        return promotionCodeRepository.findByStartTimeLessThanEqualAndEndTimeGreaterThanEqualAndUsageLimitGreaterThan(
            endOfMonth, startOfMonth, 0);
    }
} 