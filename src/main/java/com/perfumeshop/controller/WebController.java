package com.perfumeshop.controller;

import com.perfumeshop.service.ProductService;
import com.perfumeshop.service.CategoryService;
import com.perfumeshop.service.PromotionCodeService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/")
public class WebController {
    private static final Logger logger = LoggerFactory.getLogger(WebController.class);
    
    private final ProductService productService;
    private final CategoryService categoryService;
    private final PromotionCodeService promotionCodeService;

    @Autowired
    public WebController(ProductService productService, 
                        CategoryService categoryService,
                        PromotionCodeService promotionCodeService) {
        this.productService = productService;
        this.categoryService = categoryService;
        this.promotionCodeService = promotionCodeService;
    }

    @GetMapping
    public String home(Model model) {
        try {
            model.addAttribute("bestSellers", productService.getBestSellers());
            model.addAttribute("newArrivals", productService.getNewArrivals());
            model.addAttribute("featuredCategories", categoryService.getFeaturedCategories());
            model.addAttribute("currentMonthPromotions", promotionCodeService.findActivePromotionsInCurrentMonth());
            return "index";
        } catch (Exception e) {
            logger.error("Error loading home page", e);
            model.addAttribute("error", "Có lỗi xảy ra khi tải trang chủ");
            model.addAttribute("message", "Vui lòng thử lại sau");
            return "error";
        }
    }

    @GetMapping("/contact")
    public String contact() {
        return "contact";
    }
} 