package com.shoestore.controller.admin;

import com.shoestore.dto.request.ProductRequest;
import com.shoestore.dto.response.ProductResponse;
import com.shoestore.entity.*;
import com.shoestore.repository.*;
import com.shoestore.service.BrandService;
import com.shoestore.service.CategoryService;
import com.shoestore.service.ProductService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.ArrayList;
import java.util.List;

@Controller
@RequestMapping("/admin/products")
@PreAuthorize("hasAnyRole('ADMIN','STAFF','CUSTOMER')")
@RequiredArgsConstructor
public class AdminProductController {

    private final ProductService      productService;
    private final BrandService        brandService;
    private final CategoryService     categoryService;
    private final ProductRepository   productRepository;
    private final ProductVariantRepository variantRepository;
    private final ProductImageRepository   imageRepository;
    private final ColorRepository     colorRepository;
    private final SizeRepository      sizeRepository;

    private void addFormData(Model model) {
        model.addAttribute("brands",     brandService.findAll());
        model.addAttribute("categories", categoryService.findAll());
        model.addAttribute("colors",     colorRepository.findAll());
        model.addAttribute("sizes",      sizeRepository.findAll());
    }

    @GetMapping
    public String list(@RequestParam(defaultValue = "0")  int    page,
                       @RequestParam(defaultValue = "12") int    size,
                       @RequestParam(required = false)    String keyword,
                       Model model) {
        var pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
        model.addAttribute("products",
            keyword != null && !keyword.isBlank()
                ? productService.search(keyword, pageable)
                : productService.findAll(pageable));
        model.addAttribute("keyword", keyword);
        return "admin/product/list";
    }

    @GetMapping("/new")
    public String createForm(Model model) {
        model.addAttribute("product",          new ProductRequest());
        model.addAttribute("productId",        null);
        model.addAttribute("existingVariants", List.of());
        model.addAttribute("existingImages",   List.of());
        addFormData(model);
        return "admin/product/form";
    }

    @PostMapping("/new")
    public String create(@Valid @ModelAttribute("product") ProductRequest request,
                         BindingResult result,
                         @RequestParam(value = "variants_sizeId",    required = false) List<Long>   sizeIds,
                         @RequestParam(value = "variants_colorId",   required = false) List<Long>   colorIds,
                         @RequestParam(value = "variants_stock",     required = false) List<Integer> stocks,
                         @RequestParam(value = "variants_price",     required = false) List<Double>  variantPrices,
                         @RequestParam(value = "variants_priceSale", required = false) List<Double>  variantSalePrices,
                         @RequestParam(value = "variants_sku",       required = false) List<String>  skus,
                         @RequestParam(value = "imageUrls",          required = false) List<String>  imageUrls,
                         @RequestParam(value = "mainImageIndex",     required = false, defaultValue = "0") int mainIndex,
                         Model model, RedirectAttributes ra) {
        if (result.hasErrors()) {
            addFormData(model);
            model.addAttribute("productId",        null);
            model.addAttribute("existingVariants", List.of());
            model.addAttribute("existingImages",   List.of());
            return "admin/product/form";
        }

        ProductResponse saved = productService.create(request);
        Product product = productRepository.findById(saved.getId()).orElseThrow();

        saveVariants(product, sizeIds, colorIds, stocks, variantPrices, variantSalePrices, skus);
        saveImages(product, imageUrls, mainIndex);

        ra.addFlashAttribute("success", "Đã thêm sản phẩm: " + saved.getName());
        return "redirect:/admin/products";
    }

    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable Long id, Model model) {
        ProductResponse resp = productService.findById(id);
        ProductRequest req = toRequest(resp);
        model.addAttribute("product",          req);
        model.addAttribute("productId",        id);
        model.addAttribute("existingVariants", resp.getVariants());
        model.addAttribute("existingImages",   resp.getImages());
        addFormData(model);
        return "admin/product/form";
    }

    @PostMapping("/{id}/edit")
    public String update(@PathVariable Long id,
                         @Valid @ModelAttribute("product") ProductRequest request,
                         BindingResult result,
                         @RequestParam(value = "variants_sizeId",    required = false) List<Long>    sizeIds,
                         @RequestParam(value = "variants_colorId",   required = false) List<Long>    colorIds,
                         @RequestParam(value = "variants_stock",     required = false) List<Integer>  stocks,
                         @RequestParam(value = "variants_price",     required = false) List<Double>   variantPrices,
                         @RequestParam(value = "variants_priceSale", required = false) List<Double>   variantSalePrices,
                         @RequestParam(value = "variants_sku",       required = false) List<String>   skus,
                         @RequestParam(value = "imageUrls",          required = false) List<String>   imageUrls,
                         @RequestParam(value = "mainImageIndex",     required = false, defaultValue = "0") int mainIndex,
                         Model model, RedirectAttributes ra) {
        if (result.hasErrors()) {
            addFormData(model);
            model.addAttribute("productId", id);
            model.addAttribute("existingVariants", List.of());
            model.addAttribute("existingImages",   List.of());
            return "admin/product/form";
        }

        productService.update(id, request);
        Product product = productRepository.findById(id).orElseThrow();

        // Clear old variants and images, then save new ones
        variantRepository.deleteAll(variantRepository.findByProductId(id));
        imageRepository.deleteAll(imageRepository.findByProductId(id));

        saveVariants(product, sizeIds, colorIds, stocks, variantPrices, variantSalePrices, skus);
        saveImages(product, imageUrls, mainIndex);

        ra.addFlashAttribute("success", "Đã cập nhật sản phẩm!");
        return "redirect:/admin/products";
    }

    @PostMapping("/{id}/delete")
    @PreAuthorize("hasRole('ADMIN','CUSTOMER')")
    public String delete(@PathVariable Long id, RedirectAttributes ra) {
        // Delete variants and images first
        variantRepository.deleteAll(variantRepository.findByProductId(id));
        imageRepository.deleteAll(imageRepository.findByProductId(id));
        productService.delete(id);
        ra.addFlashAttribute("success", "Đã xóa sản phẩm.");
        return "redirect:/admin/products";
    }

    // ---- Helpers ----

    private void saveVariants(Product product,
                              List<Long> sizeIds, List<Long> colorIds,
                              List<Integer> stocks, List<Double> prices,
                              List<Double> salePrices, List<String> skus) {
        if (sizeIds == null || sizeIds.isEmpty()) return;

        List<ProductVariant> variants = new ArrayList<>();
        for (int i = 0; i < sizeIds.size(); i++) {
            Long sizeId  = get(sizeIds,  i);
            Long colorId = get(colorIds, i);
            if (sizeId == null && colorId == null) continue;

            Size  size  = (sizeId  != null) ? sizeRepository.findById(sizeId).orElse(null)   : null;
            Color color = (colorId != null) ? colorRepository.findById(colorId).orElse(null) : null;

            ProductVariant v = ProductVariant.builder()
                    .product(product)
                    .size(size)
                    .color(color)
                    .stock(get(stocks, i) != null ? get(stocks, i) : 0)
                    .price(get(prices, i) != null ? get(prices, i) : product.getPrice())
                    .priceSale(get(salePrices, i))
                    .sku(get(skus, i))
                    .sold(0)
                    .build();
            variants.add(v);
        }
        variantRepository.saveAll(variants);
    }

    private void saveImages(Product product, List<String> imageUrls, int mainIndex) {
        if (imageUrls == null || imageUrls.isEmpty()) return;

        List<ProductImage> images = new ArrayList<>();
        for (int i = 0; i < imageUrls.size(); i++) {
            String url = imageUrls.get(i);
            if (url == null || url.isBlank()) continue;
            images.add(ProductImage.builder()
                    .product(product)
                    .imageUrl(url.trim())
                    .isMain(i == mainIndex)
                    .build());
        }
        imageRepository.saveAll(images);
    }

    private ProductRequest toRequest(ProductResponse r) {
        return ProductRequest.builder()
                .name(r.getName()).slug(r.getSlug()).description(r.getDescription())
                .price(r.getPrice()).priceSale(r.getPriceSale())
                .brandId(r.getBrandId()).categoryId(r.getCategoryId())
                .gender(r.getGender()).ageGroup(r.getAgeGroup())
                .isHot(r.getIsHot()).isFeatured(r.getIsFeatured()).isSale(r.getIsSale())
                .status(r.getStatus()).build();
    }

    private <T> T get(List<T> list, int i) {
        return (list != null && i < list.size()) ? list.get(i) : null;
    }
}
