package com.perfumeshop.controller.admin;

import com.perfumeshop.entity.PromotionCode;
import com.perfumeshop.service.PromotionCodeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import javax.validation.Valid;
import java.util.Optional;

@Controller
@RequestMapping("/admin/promotion-codes")
public class PromotionCodeAdminController {
    private final PromotionCodeService promotionCodeService;

    @Autowired
    public PromotionCodeAdminController(PromotionCodeService promotionCodeService) {
        this.promotionCodeService = promotionCodeService;
    }

    @GetMapping
    public String list(@RequestParam(defaultValue = "0") int page,
                      @RequestParam(defaultValue = "10") int size,
                      Model model) {
        PageRequest pageRequest = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "id"));
        Page<PromotionCode> promotionPage = promotionCodeService.findAll(pageRequest);
        model.addAttribute("promotionCodes", promotionPage.getContent());
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", promotionPage.getTotalPages());
        model.addAttribute("size", size);
        return "admin/promotion/list";
    }

    @GetMapping("/create")
    public String createForm(Model model) {
        model.addAttribute("promotionCode", new PromotionCode());
        return "admin/promotion/form";
    }

    @PostMapping("/create")
    public String create(@ModelAttribute @Valid PromotionCode promotionCode, BindingResult result, RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            return "admin/promotion/form";
        }
        promotionCodeService.save(promotionCode);
        redirectAttributes.addFlashAttribute("success", "Tạo mã khuyến mãi thành công!");
        return "redirect:/admin/promotion-codes";
    }

    @GetMapping("/edit/{id}")
    public String editForm(@PathVariable Long id, Model model, RedirectAttributes redirectAttributes) {
        Optional<PromotionCode> promotionCode = promotionCodeService.findById(id);
        if (promotionCode.isPresent()) {
            model.addAttribute("promotionCode", promotionCode.get());
            return "admin/promotion/form";
        } else {
            redirectAttributes.addFlashAttribute("error", "Không tìm thấy mã khuyến mãi!");
            return "redirect:/admin/promotion-codes";
        }
    }

    @PostMapping("/edit/{id}")
    public String edit(@PathVariable Long id, @ModelAttribute @Valid PromotionCode promotionCode, BindingResult result, RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            return "admin/promotion/form";
        }
        promotionCode.setId(id);
        promotionCodeService.save(promotionCode);
        redirectAttributes.addFlashAttribute("success", "Cập nhật mã khuyến mãi thành công!");
        return "redirect:/admin/promotion-codes";
    }

    @PostMapping("/delete/{id}")
    public String delete(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        promotionCodeService.deleteById(id);
        redirectAttributes.addFlashAttribute("success", "Xóa mã khuyến mãi thành công!");
        return "redirect:/admin/promotion-codes";
    }
} 