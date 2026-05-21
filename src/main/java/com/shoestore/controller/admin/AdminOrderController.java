package com.shoestore.controller.admin;

import com.shoestore.service.OrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin/orders")
@PreAuthorize("hasAnyRole('ADMIN','STAFF','CUSTOMER')")
@RequiredArgsConstructor
public class AdminOrderController {

    private final OrderService orderService;

    @GetMapping
    public String list(@RequestParam(defaultValue = "0")  int    page,
                       @RequestParam(defaultValue = "15") int    size,
                       @RequestParam(required = false)    String status,
                       Model model) {
        var pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
        var orders   = (status != null && !status.isBlank())
                ? orderService.findByStatus(status, pageable)
                : orderService.findAll(pageable);
        model.addAttribute("orders",         orders);
        model.addAttribute("selectedStatus", status);
        return "admin/order/list";
    }

    @GetMapping("/{id}")
    public String detail(@PathVariable Long id, Model model) {
        model.addAttribute("order", orderService.findById(id));
        return "admin/order/detail";
    }

    @PostMapping("/{id}/status")
    public String updateStatus(@PathVariable Long id,
                               @RequestParam String status,
                               RedirectAttributes ra) {
        orderService.updateStatus(id, status);
        ra.addFlashAttribute("success", "Đã cập nhật trạng thái: " + status);
        return "redirect:/admin/orders/" + id;
    }
}
