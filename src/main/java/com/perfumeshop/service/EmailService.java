package com.perfumeshop.service;

import com.perfumeshop.entity.Order;
import com.perfumeshop.entity.User;

public interface EmailService {
    void sendVerificationEmail(User user);
    void sendPasswordResetEmail(User user);
    void sendOrderConfirmationEmail(Order order);
    void sendOrderCancellationEmail(Order order);
    void sendOrderStatusUpdateEmail(Order order, String oldStatus, String newStatus);
    void sendPaymentStatusUpdateEmail(Order order, String oldStatus, String newStatus);
} 