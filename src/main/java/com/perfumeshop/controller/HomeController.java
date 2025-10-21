package com.perfumeshop.controller;

import com.perfumeshop.service.ProductService;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/")
public class HomeController {
    private final ProductService productService;

    public HomeController(ProductService productService) {
        this.productService = productService;
    }

//    @GetMapping
//    public String home(Model model) {
//        // Add latest products
////        model.addAttribute("latestProducts", productService.getLatestProducts(6));
//
//        // Add latest blogs
//        model.addAttribute("latestBlogs", blogService.getLatestBlogs(3));
//
//        return "index";
//    }
} 