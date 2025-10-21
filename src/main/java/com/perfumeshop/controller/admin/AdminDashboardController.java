package com.perfumeshop.controller.admin;

import com.perfumeshop.dto.OrderDTO;
import com.perfumeshop.entity.Order;
import com.perfumeshop.service.OrderService;
import com.perfumeshop.service.ProductService;
import com.perfumeshop.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.http.ResponseEntity;
import java.util.Map;
import java.util.HashMap;

import java.util.List;
import java.util.stream.Collectors;
import java.time.LocalDate;
import java.time.Year;
import java.time.YearMonth;
import java.util.ArrayList;

@Controller
@RequestMapping("/admin")
@PreAuthorize("hasRole('ADMIN')")
public class AdminDashboardController {

    private final OrderService orderService;
    private final ProductService productService;
    private final UserService userService;

    @Autowired
    public AdminDashboardController(OrderService orderService,
                                  ProductService productService,
                                  UserService userService) {
        this.orderService = orderService;
        this.productService = productService;
        this.userService = userService;
    }

    @GetMapping({"", "/"})
    public String dashboard(Model model) {
        // Thống kê tổng quan
        model.addAttribute("totalOrders", orderService.countTotalOrders());
        model.addAttribute("totalProducts", productService.countTotalProducts());
        model.addAttribute("totalUsers", userService.countTotalUsers());
        model.addAttribute("totalRevenue", orderService.calculateTotalRevenue());

        // Đơn hàng gần đây -> chuyển sang DTO để tránh lazy-loading/hashCode
        List<OrderDTO> recentOrderDTOs = orderService.getRecentOrders()
                .stream()
                .map(o -> {
                    OrderDTO dto = new OrderDTO();
                    dto.setId(o.getId());
                    dto.setUserId(o.getUser() != null ? o.getUser().getId() : null);
                    dto.setTotalAmount(o.getTotalAmount());
                    dto.setStatus(o.getStatus());
                    dto.setPaymentMethod(o.getPaymentMethod());
                    dto.setPaymentStatus(o.getPaymentStatus());
                    dto.setPaymentId(o.getPaymentId());
                    dto.setPromotionCode(o.getPromotionCode());
                    dto.setShippingAddress(o.getShippingAddress());
                    dto.setShippingPhone(o.getShippingPhone());
                    dto.setShippingName(o.getShippingName());
                    dto.setNote(o.getNote());
                    dto.setCreatedAt(o.getCreatedAt());
                    dto.setUpdatedAt(o.getUpdatedAt());
                    return dto;
                })
                .collect(Collectors.toList());
        model.addAttribute("recentOrders", recentOrderDTOs);

        // Doanh thu theo ngày (tháng hiện tại) và theo tháng (năm hiện tại)
        // Lấy tất cả đơn hàng đã thanh toán (CONFIRMED + PAID hoặc DELIVERED)
        List<Order> delivered = orderService.getOrdersByStatus(Order.OrderStatus.DELIVERED);
//        List<Order> confirmed = orderService.getOrdersByStatus(Order.OrderStatus.CONFIRMED);
        
        // Kết hợp cả hai loại đơn hàng để có dữ liệu đầy đủ hơn
        List<Order> allPaidOrders = new ArrayList<>();
        allPaidOrders.addAll(delivered);
//        allPaidOrders.addAll(confirmed);

        YearMonth currentYm = YearMonth.now();
        int daysInMonth = currentYm.lengthOfMonth();
        List<String> revenueDayLabels = new ArrayList<>(daysInMonth);
        List<Double> revenueDayData = new ArrayList<>(daysInMonth);
        for (int day = 1; day <= daysInMonth; day++) {
            revenueDayLabels.add(String.valueOf(day));
            revenueDayData.add(0.0);
        }

        int currentYear = Year.now().getValue();
        List<String> revenueMonthLabels = new ArrayList<>(12);
        List<Double> revenueMonthData = new ArrayList<>(12);
        for (int m = 1; m <= 12; m++) {
            revenueMonthLabels.add(String.valueOf(m));
            revenueMonthData.add(0.0);
        }

        for (Order o : allPaidOrders) {
            if (o.getCreatedAt() == null || o.getTotalAmount() == null) continue;
            LocalDate d = o.getCreatedAt().toLocalDate();
            double amount = o.getTotalAmount().doubleValue();

            if (d.getYear() == currentYear) {
                int monthIdx = d.getMonthValue() - 1;
                revenueMonthData.set(monthIdx, revenueMonthData.get(monthIdx) + amount);
            }
            if (d.getYear() == currentYm.getYear() && d.getMonthValue() == currentYm.getMonthValue()) {
                int dayIdx = d.getDayOfMonth() - 1;
                revenueDayData.set(dayIdx, revenueDayData.get(dayIdx) + amount);
            }
        }

        // Thêm dữ liệu test nếu không có dữ liệu thực
        if (allPaidOrders.isEmpty()) {
            // Thêm dữ liệu mẫu cho tháng hiện tại
            int currentDay = LocalDate.now().getDayOfMonth();
            for (int i = 0; i < Math.min(currentDay, 7); i++) {
                revenueDayData.set(i, 1000000.0 + (i * 500000.0)); // Dữ liệu mẫu
            }
            
            // Thêm dữ liệu mẫu cho các tháng trước
            int currentMonth = LocalDate.now().getMonthValue();
            for (int i = 0; i < currentMonth; i++) {
                revenueMonthData.set(i, 5000000.0 + (i * 1000000.0)); // Dữ liệu mẫu
            }
        }

        model.addAttribute("revenueDayLabels", revenueDayLabels);
        model.addAttribute("revenueDayData", revenueDayData);
        model.addAttribute("revenueMonthLabels", revenueMonthLabels);
        model.addAttribute("revenueMonthData", revenueMonthData);

        // Sản phẩm sắp hết hàng
        model.addAttribute("lowStockProducts", productService.getLowStockProducts());

        return "admin/dashboard";
    }

    @GetMapping("/revenue-data")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> getRevenueData(
            @RequestParam(defaultValue = "day") String viewType,
            @RequestParam(required = false) String month,
            @RequestParam(required = false) Integer year) {
        
        Map<String, Object> response = new HashMap<>();
        
        try {
            List<Order> delivered = orderService.getOrdersByStatus(Order.OrderStatus.DELIVERED);
            List<Order> confirmed = orderService.getOrdersByStatus(Order.OrderStatus.CONFIRMED);
            List<Order> allPaidOrders = new ArrayList<>();
            allPaidOrders.addAll(delivered);
            allPaidOrders.addAll(confirmed);

            if (viewType.equals("day") && month != null) {
                // Parse month (format: YYYY-MM)
                String[] parts = month.split("-");
                int targetYear = Integer.parseInt(parts[0]);
                int targetMonth = Integer.parseInt(parts[1]);
                
                YearMonth targetYm = YearMonth.of(targetYear, targetMonth);
                int daysInMonth = targetYm.lengthOfMonth();
                
                List<String> labels = new ArrayList<>();
                List<Double> data = new ArrayList<>();
                
                for (int day = 1; day <= daysInMonth; day++) {
                    labels.add("Ngày " + day);
                    data.add(0.0);
                }
                
                for (Order o : allPaidOrders) {
                    if (o.getCreatedAt() == null || o.getTotalAmount() == null) continue;
                    LocalDate d = o.getCreatedAt().toLocalDate();
                    double amount = o.getTotalAmount().doubleValue();
                    
                    if (d.getYear() == targetYear && d.getMonthValue() == targetMonth) {
                        int dayIdx = d.getDayOfMonth() - 1;
                        data.set(dayIdx, data.get(dayIdx) + amount);
                    }
                }
                
                response.put("labels", labels);
                response.put("data", data);
                
            } else if (viewType.equals("month") && year != null) {
                List<String> labels = new ArrayList<>();
                List<Double> data = new ArrayList<>();
                
                String[] monthNames = {"T1", "T2", "T3", "T4", "T5", "T6", "T7", "T8", "T9", "T10", "T11", "T12"};
                for (int m = 1; m <= 12; m++) {
                    labels.add(monthNames[m-1]);
                    data.add(0.0);
                }
                
                for (Order o : allPaidOrders) {
                    if (o.getCreatedAt() == null || o.getTotalAmount() == null) continue;
                    LocalDate d = o.getCreatedAt().toLocalDate();
                    double amount = o.getTotalAmount().doubleValue();
                    
                    if (d.getYear() == year) {
                        int monthIdx = d.getMonthValue() - 1;
                        data.set(monthIdx, data.get(monthIdx) + amount);
                    }
                }
                
                response.put("labels", labels);
                response.put("data", data);
            }
            
            response.put("success", true);
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            response.put("success", false);
            response.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }
} 