package com.perfumeshop.service;

import com.perfumeshop.entity.Order;

import java.util.Map;

public interface PaymentService {
    String createPaymentUrl(Order order) throws Exception;
    boolean validatePaymentResponse(Map<String, String> response);
} 