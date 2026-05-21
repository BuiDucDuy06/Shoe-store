package com.shoestore.controller;

import com.shoestore.service.BrandService;
import com.shoestore.service.CategoryService;
import com.shoestore.service.ProductService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequiredArgsConstructor
public class ShopController {

    private final ProductService productService;
    private final BrandService brandService;
    private final CategoryService categoryService;

    @ModelAttribute
    public void addGlobals(Model model) {
        model.addAttribute("navBrands", brandService.findAll());
        model.addAttribute("categories", categoryService.findRootCategories());
        model.addAttribute("brands", brandService.findAll());
    }

    @GetMapping("/shop")
    public String shop(@RequestParam(defaultValue = "0") int page,
                       @RequestParam(defaultValue = "12") int size,
                       @RequestParam(required = false) Long brandId,
                       @RequestParam(required = false) Long categoryId,
                       @RequestParam(defaultValue = "createdAt") String sortBy,
                       @RequestParam(defaultValue = "desc") String dir,
                       Model model) {

        var sort = dir.equals("asc") ? Sort.by(sortBy).ascending() : Sort.by(sortBy).descending();
        var pageable = PageRequest.of(page, size, sort);

        var products = brandId != null ? productService.findByBrand(brandId, pageable)
                : categoryId != null   ? productService.findByCategory(categoryId, pageable)
                : productService.findByStatus("ACTIVE", pageable);

        model.addAttribute("products", products);
        model.addAttribute("selectedBrand", brandId);
        model.addAttribute("selectedCategory", categoryId);
        model.addAttribute("sortBy", sortBy);
        model.addAttribute("dir", dir);
        return "client/shop";
    }

    @GetMapping("/product/{slug}")
    public String detail(@PathVariable String slug, Model model) {
        var product = productService.findBySlug(slug);
        productService.incrementViewCount(product.getId());
        model.addAttribute("product", product);
        return "client/product-detail";
    }

    @GetMapping("/search")
    public String search(@RequestParam String keyword,
                         @RequestParam(defaultValue = "0") int page,
                         @RequestParam(defaultValue = "12") int size,
                         Model model) {
        var pageable = PageRequest.of(page, size);
        model.addAttribute("products", productService.search(keyword, pageable));
        model.addAttribute("keyword", keyword);
        return "client/shop";
    }
}
