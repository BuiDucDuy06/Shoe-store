package com.shoestore.controller;

import com.shoestore.dto.request.RegisterRequest;
import com.shoestore.service.BrandService;
import com.shoestore.service.CategoryService;
import com.shoestore.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequiredArgsConstructor
public class AuthController {

    private final UserService userService;
    private final BrandService brandService;
    private final CategoryService categoryService;

    @ModelAttribute
    public void addGlobals(Model model) {
        model.addAttribute("navBrands", brandService.findAll());
        model.addAttribute("categories", categoryService.findRootCategories());
    }

    @GetMapping("/login")
    public String loginPage() {
        return "client/login";
    }

    @GetMapping("/register")
    public String registerPage(Model model) {
        model.addAttribute("register", new RegisterRequest());
        return "client/register";
    }

    @PostMapping("/register")
    public String register(@Valid @ModelAttribute("register") RegisterRequest request,
                           BindingResult result,
                           RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) return "client/register";
        try {
            userService.register(request);
            redirectAttributes.addFlashAttribute("success", "Đăng ký thành công! Hãy đăng nhập.");
            return "redirect:/login";
        } catch (IllegalArgumentException ex) {
            result.rejectValue("username", "error.register", ex.getMessage());
            return "client/register";
        }
    }
}
