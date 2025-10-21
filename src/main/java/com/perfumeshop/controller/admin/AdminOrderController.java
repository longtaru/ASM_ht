package com.perfumeshop.controller.admin;

import com.perfumeshop.admin.service.AdminOrderService;
import com.perfumeshop.dto.OrderDTO;
import com.perfumeshop.dto.OrderItemDTO;
import com.perfumeshop.entity.Order;
import com.perfumeshop.service.OrderService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;
import java.util.List;

@Controller
@RequestMapping("/admin/orders")
@PreAuthorize("hasRole('ADMIN')")
public class AdminOrderController {
    private final AdminOrderService adminOrderService;
    private final OrderService orderService;

    public AdminOrderController(AdminOrderService adminOrderService, OrderService orderService) {
        this.adminOrderService = adminOrderService;
        this.orderService = orderService;
    }

    @GetMapping
    public String listOrders(@RequestParam(defaultValue = "0") int page,
                           @RequestParam(defaultValue = "10") int size,
                           @RequestParam(required = false) String status,
                           @RequestParam(required = false) String keyword,
                           Model model) {
        PageRequest pageRequest = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
        Page<OrderDTO> ordersPage = adminOrderService.getAllOrders(keyword, pageRequest);

        model.addAttribute("orders", ordersPage);
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", ordersPage.getTotalPages());
        model.addAttribute("selectedStatus", status);
        model.addAttribute("keyword", keyword);

        // Add order statistics
        model.addAttribute("totalOrders", adminOrderService.getTotalOrders());
        model.addAttribute("pendingOrders", adminOrderService.getOrdersByStatus(Order.OrderStatus.PENDING));
        model.addAttribute("shippingOrders", adminOrderService.getOrdersByStatus(Order.OrderStatus.SHIPPING));
        model.addAttribute("deliveredOrders", adminOrderService.getOrdersByStatus(Order.OrderStatus.DELIVERED));
        model.addAttribute("cancelledOrders", adminOrderService.getOrdersByStatus(Order.OrderStatus.CANCELLED));

        // Add payment statistics
        model.addAttribute("paidOrders", adminOrderService.getOrdersByPaymentStatus(Order.PaymentStatus.PAID));

        // Add revenue statistics
        model.addAttribute("totalRevenue", adminOrderService.getTotalRevenue());
        model.addAttribute("deliveredRevenue", adminOrderService.getRevenueByStatus(Order.OrderStatus.DELIVERED));
        model.addAttribute("paidRevenue", adminOrderService.getRevenueByPaymentStatus(Order.PaymentStatus.PAID));

        return "admin/orders";
    }

    @GetMapping("/admin/orders/{id}")
    public String getOrderDetail(@PathVariable Long id, Model model) {
        // 1. Lấy Order entity từ database
        Order order = orderService.findById(id);
        if (order == null) {
            return "redirect:/admin/orders"; // hoặc trang lỗi
        }

        // 2. Map sang OrderDTO
        OrderDTO dto = new OrderDTO();
        dto.setId(order.getId());
        dto.setShippingName(order.getShippingName());
        dto.setShippingPhone(order.getShippingPhone());
        dto.setShippingAddress(order.getShippingAddress());
        dto.setNote(order.getNote());
        dto.setTotalAmount(order.getTotalAmount());


        // map items
        List<OrderItemDTO> itemDTOs = order.getItems().stream().map(item -> {
            OrderItemDTO i = new OrderItemDTO();
            i.setId(item.getId());
            i.setProductId(item.getProduct().getId());
            i.setProductName(item.getProduct().getName());
            i.setProductImage(item.getProduct().getImageUrl());
            i.setPrice(item.getPrice());
            i.setQuantity(item.getQuantity());
            i.setSubTotal(item.getPrice().multiply(BigDecimal.valueOf(item.getQuantity())));
            return i;
        }).toList();
        dto.setItems(itemDTOs);

        // 3. Thêm DTO vào model để Thymeleaf render
        model.addAttribute("order", dto);

        return "admin/order-detail"; // tên file HTML
    }

    @PostMapping("/{id}/status")
    public String updateOrderStatus(@PathVariable Long id,
                                  @RequestParam Order.OrderStatus status,
                                  @RequestParam(required = false) String note,
                                  RedirectAttributes redirectAttributes) {
        try {
            adminOrderService.updateOrderStatus(id, status, note);
            redirectAttributes.addFlashAttribute("success", "Trạng thái đơn hàng đã được cập nhật thành công");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Lỗi: " + e.getMessage());
        }

        return "redirect:/admin/orders";
    }

    @PostMapping("/{id}/payment-status")
    public String updatePaymentStatus(@PathVariable Long id,
                                    @RequestParam Order.PaymentStatus status,
                                    @RequestParam(required = false) String note,
                                    RedirectAttributes redirectAttributes) {
        try {
            adminOrderService.updatePaymentStatus(id, status, note);
            redirectAttributes.addFlashAttribute("success", "Trạng thái thanh toán đã được cập nhật thành công");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Lỗi: " + e.getMessage());
        }

        return "redirect:/admin/orders/" + id;
    }

    @PostMapping("/process")
    public String processOrder(@RequestParam Long orderId,
                             RedirectAttributes redirectAttributes) {
        try {
            adminOrderService.updateOrderStatus(orderId, Order.OrderStatus.CONFIRMED, "Đơn hàng đã được xác nhận");
            redirectAttributes.addFlashAttribute("success", "Đơn hàng đã được xác nhận thành công");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Lỗi: " + e.getMessage());
        }
        return "redirect:/admin/orders";
    }

    @PostMapping("/cancel")
    public String cancelOrder(@RequestParam Long orderId,
                            @RequestParam String reason,
                            RedirectAttributes redirectAttributes) {
        try {
            adminOrderService.updateOrderStatus(orderId, Order.OrderStatus.CANCELLED, reason);
            redirectAttributes.addFlashAttribute("success", "Đơn hàng đã được hủy thành công");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Lỗi: " + e.getMessage());
        }
        return "redirect:/admin/orders";
    }

    @PostMapping("/{id}/delete")
    public String deleteOrder(@PathVariable Long id,
                            RedirectAttributes redirectAttributes) {
        try {
            adminOrderService.deleteOrder(id);
            redirectAttributes.addFlashAttribute("success", "Đơn hàng đã được xóa thành công");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Lỗi: " + e.getMessage());
        }

        return "redirect:/admin/orders";
    }

    @GetMapping("/export")
    public String exportOrders(@RequestParam(required = false) String status,
                             @RequestParam(required = false) String startDate,
                             @RequestParam(required = false) String endDate) {
        // TODO: Implement export orders to Excel/CSV
        return "redirect:/admin/orders";
    }
} 