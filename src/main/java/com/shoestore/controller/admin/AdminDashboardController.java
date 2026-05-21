package com.shoestore.controller.admin;

import com.shoestore.service.OrderService;
import com.shoestore.service.ProductService;
import com.shoestore.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/admin")
@PreAuthorize("hasAnyRole('ADMIN','STAFF','CUSTOMER')")
@RequiredArgsConstructor
public class AdminDashboardController {

    private final ProductService productService;
    private final OrderService   orderService;
    private final UserService    userService;

    @GetMapping({"", "/"})
    public String dashboard(Model model) {
        model.addAttribute("totalProducts",
            productService.findAll(PageRequest.of(0, 1)).getTotalElements());
        model.addAttribute("totalOrders",
            orderService.findAll(PageRequest.of(0, 1)).getTotalElements());
        model.addAttribute("totalUsers",
            userService.findAll(PageRequest.of(0, 1)).getTotalElements());
        model.addAttribute("recentOrders",
            orderService.findAll(
                PageRequest.of(0, 8, Sort.by("createdAt").descending())
            ).getContent());
        model.addAttribute("hotProducts",
            productService.findHotProducts());
        return "admin/dashboard";
    }
}
