package com.perfumeshop.Scheduler;

import com.perfumeshop.entity.Order;
import com.perfumeshop.repository.OrderRepository;
import com.perfumeshop.service.OrderService;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import javax.transaction.Transactional;
import java.time.LocalDateTime;
import java.util.List;

@Component
public class OrderPaymentScheduler {

    private final OrderService orderService;
    private final OrderRepository repo ;

    public OrderPaymentScheduler(OrderService orderService, OrderRepository repo) {
        this.orderService = orderService;
        this.repo = repo;
    }

    //
    @Scheduled(fixedRate = 10 * 1000)
    @Transactional
    public void cancelPendingVnPayOrders() {
        LocalDateTime now = LocalDateTime.now();
        List<Order> pendingOrders = repo.findByPaymentMethodAndPaymentStatusAndCreatedAtBefore(
                Order.PaymentMethod.VNPAY, Order.PaymentStatus.PENDING, now.minusMinutes(5)
        );

        for (Order order : pendingOrders) {
            order.setStatus(Order.OrderStatus.CANCELLED);
            order.setPaymentStatus(Order.PaymentStatus.FAILED);
            order.setUpdatedAt(LocalDateTime.now());
            repo.save(order);
            System.out.println("Đã hủy đơn hàng: " + order.getId());
        }
    }

}
