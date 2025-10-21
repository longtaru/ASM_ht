package com.perfumeshop.controller;

import com.perfumeshop.dto.CartItemDTO;
import com.perfumeshop.dto.OrderDTO;
import com.perfumeshop.dto.OrderItemDTO;
import com.perfumeshop.entity.Order;
import com.perfumeshop.entity.User;
import com.perfumeshop.entity.PromotionCode;
import com.perfumeshop.service.CartService;
import com.perfumeshop.service.OrderService;
import com.perfumeshop.service.UserService;
import com.perfumeshop.service.PromotionCodeService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Controller
@RequestMapping("/checkout")
public class WebCheckoutController {
    private final CartService cartService;
    private final UserService userService;
    private final OrderService orderService;
    private final PromotionCodeService promotionCodeService;

    public WebCheckoutController(CartService cartService, UserService userService, OrderService orderService, PromotionCodeService promotionCodeService) {
        this.cartService = cartService;
        this.userService = userService;
        this.orderService = orderService;
        this.promotionCodeService = promotionCodeService;
    }

    @GetMapping
    public String showCheckoutPage(@AuthenticationPrincipal UserDetails userDetails, Model model,
                                   @RequestParam(value = "promotionCode", required = false) String promotionCode,
                                   @RequestParam(value = "applyPromotion", required = false) String applyPromotion) {
        if (userDetails == null) {
            return "redirect:/login?redirect=/checkout";
        }

        try {
            User user = userService.getUserByEmail(userDetails.getUsername());
            Long userId = user.getId();

            if (cartService.getCartItems(userId).isEmpty()) {
                return "redirect:/cart";
            }

            model.addAttribute("cartItems", cartService.getCartItems(userId));
            model.addAttribute("user", user);
            model.addAttribute("shippingFee", 0);

            double totalAmount = cartService.calculateTotal(userId);
            double originalTotalAmount = totalAmount;
            double discountAmount = 0;
            String promotionMessage = null;
            if (promotionCode != null && !promotionCode.isEmpty() && applyPromotion != null) {
                PromotionCode promo = promotionCodeService.findByCode(promotionCode.trim());
                if (promo != null &&
                    promo.getStartTime().isBefore(LocalDateTime.now()) &&
                    promo.getEndTime().isAfter(LocalDateTime.now()) &&
                    promo.getUsageLimit() > 0) {
                    discountAmount = totalAmount * promo.getDiscountPercent() / 100.0;
                    totalAmount -= discountAmount;
                    promotionMessage = "Áp dụng mã thành công! Giảm " + promo.getDiscountPercent() + "%";
                    model.addAttribute("promotionCode", promotionCode);
                } else {
                    promotionMessage = "Mã khuyến mãi không hợp lệ hoặc đã hết hạn/lượt dùng!";
                    model.addAttribute("promotionCode", promotionCode);
                }
            }
            model.addAttribute("promotionMessage", promotionMessage);
            model.addAttribute("originalTotalAmount", originalTotalAmount);
            model.addAttribute("discountAmount", discountAmount > 0 ? discountAmount : null);
            model.addAttribute("totalAmount", totalAmount);
            return "cart/checkout";
        } catch (Exception e) {
            model.addAttribute("error", "Có lỗi xảy ra: " + e.getMessage());
            return "redirect:/cart";
        }
    }

    @PostMapping
    public String processCheckout(@AuthenticationPrincipal UserDetails userDetails,
                                @RequestParam String name,
                                @RequestParam String email,
                                @RequestParam String phone,
                                @RequestParam String address,
                                @RequestParam(required = false) String note,
                                @RequestParam Order.PaymentMethod paymentMethod,
                                @RequestParam(value = "promotionCode", required = false) String promotionCode,
                                RedirectAttributes redirectAttributes) {
        if (userDetails == null) {
            return "redirect:/login?redirect=/checkout";
        }

        try {
            User user = userService.getUserByEmail(userDetails.getUsername());
            Long userId = user.getId();

            List<CartItemDTO> cartItems = cartService.getCartItems(userId);
            List<OrderItemDTO> orderItems = cartItems.stream()
                .map(cartItem -> {
                    OrderItemDTO orderItem = new OrderItemDTO();
                    orderItem.setProductId(cartItem.getProductId());
                    orderItem.setQuantity(cartItem.getQuantity());
                    orderItem.setPrice(cartItem.getPrice());
                    return orderItem;
                })
                .collect(Collectors.toList());

            OrderDTO orderDTO = new OrderDTO();
            orderDTO.setShippingName(name);
            orderDTO.setShippingPhone(phone);
            orderDTO.setShippingAddress(address);
            orderDTO.setNote(note);
            orderDTO.setPaymentMethod(paymentMethod);
            orderDTO.setOrderItems(orderItems);

            // Set promotion code if provided (calculation will be done in OrderService)
            if (promotionCode != null && !promotionCode.isEmpty()) {
                orderDTO.setPromotionCode(promotionCode.trim());
            }

            OrderDTO createdOrder = orderService.createOrder(userId, orderDTO);

            if (paymentMethod == Order.PaymentMethod.VNPAY) {
                return "redirect:/vnpay/create-payment/" + createdOrder.getId();
            } else {
                redirectAttributes.addFlashAttribute("success", "Đặt hàng thành công!");
                return "redirect:/orders/" + createdOrder.getId();
            }

        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Có lỗi xảy ra khi đặt hàng: " + e.getMessage());
            return "redirect:/checkout";
        }
    }
} 