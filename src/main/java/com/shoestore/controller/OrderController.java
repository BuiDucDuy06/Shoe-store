package com.shoestore.controller;

import com.shoestore.dto.request.OrderRequest;
import com.shoestore.service.OrderService;
import com.shoestore.service.PaymentMethodService;
import com.shoestore.service.BrandService;
import com.shoestore.service.CategoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;
    private final PaymentMethodService paymentMethodService;
    private final BrandService brandService;
    private final CategoryService categoryService;
    private final com.shoestore.repository.UserRepository userRepository;

    @ModelAttribute
    public void addGlobals(Model model) {
        model.addAttribute("navBrands", brandService.findAll());
        model.addAttribute("categories", categoryService.findRootCategories());
    }

    @GetMapping
    public String myOrders(@AuthenticationPrincipal UserDetails userDetails,
                           @RequestParam(defaultValue = "0") int page,
                           Model model) {
        Long userId = getUserId(userDetails);
        model.addAttribute("orders", orderService.findByUserId(userId, PageRequest.of(page, 10)));
        return "client/orders";
    }

    @GetMapping("/{id}")
    public String detail(@PathVariable Long id, Model model) {
        model.addAttribute("order", orderService.findById(id));
        return "client/order-detail";
    }

    @GetMapping("/checkout")
    public String checkoutForm(@AuthenticationPrincipal UserDetails userDetails, Model model) {
        model.addAttribute("paymentMethods", paymentMethodService.findAll());
        model.addAttribute("order", new OrderRequest());
        return "client/checkout";
    }

    @PostMapping("/checkout")
    public String checkout(@AuthenticationPrincipal UserDetails userDetails,
                           @ModelAttribute OrderRequest request,
                           RedirectAttributes redirectAttributes) {
        Long userId = getUserId(userDetails);
        var order = orderService.create(userId, request);
        redirectAttributes.addFlashAttribute("success", "Đặt hàng thành công!");
        return "redirect:/orders/" + order.getId();
    }

    @PostMapping("/{id}/cancel")
    public String cancel(@PathVariable Long id,
                         @AuthenticationPrincipal UserDetails userDetails,
                         RedirectAttributes redirectAttributes) {
        orderService.cancel(id, getUserId(userDetails));
        redirectAttributes.addFlashAttribute("success", "Đã huỷ đơn hàng.");
        return "redirect:/orders/" + id;
    }

    private Long getUserId(UserDetails userDetails) {
        return userRepository.findByUsername(userDetails.getUsername())
                .orElseThrow().getId();
    }
}
