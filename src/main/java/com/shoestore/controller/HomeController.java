package com.shoestore.controller;

import com.shoestore.service.BrandService;
import com.shoestore.service.CategoryService;
import com.shoestore.service.ProductService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;

@Controller
@RequiredArgsConstructor
public class HomeController {

    private final ProductService productService;
    private final BrandService brandService;
    private final CategoryService categoryService;

    @ModelAttribute
    public void addGlobalAttributes(Model model) {
        model.addAttribute("navBrands", brandService.findAll());
        model.addAttribute("categories", categoryService.findRootCategories());
    }

    @GetMapping("/")
    public String home(Model model) {
        model.addAttribute("featuredProducts", productService.findFeaturedProducts());
        model.addAttribute("hotProducts",     productService.findHotProducts());
        model.addAttribute("saleProducts",    productService.findSaleProducts());
        model.addAttribute("brands",          brandService.findAll());
        return "client/home";
    }
}
