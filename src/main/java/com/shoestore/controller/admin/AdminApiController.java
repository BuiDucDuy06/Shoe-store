package com.shoestore.controller.admin;

import com.shoestore.dto.request.BrandRequest;
import com.shoestore.dto.request.CategoryRequest;
import com.shoestore.dto.response.BrandResponse;
import com.shoestore.dto.response.CategoryResponse;
import com.shoestore.entity.Color;
import com.shoestore.entity.Size;
import com.shoestore.repository.ColorRepository;
import com.shoestore.repository.SizeRepository;
import com.shoestore.service.BrandService;
import com.shoestore.service.CategoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/admin/api")
@PreAuthorize("hasAnyRole('ADMIN','STAFF','CUSTOMER')")
@RequiredArgsConstructor
public class AdminApiController {

    private final BrandService brandService;
    private final CategoryService categoryService;
    private final ColorRepository colorRepository;
    private final SizeRepository sizeRepository;

    @PostMapping("/brands")
    public ResponseEntity<BrandResponse> createBrand(@RequestBody Map<String, String> body) {
        BrandRequest req = BrandRequest.builder()
                .name(body.get("name"))
                .slug(toSlug(body.get("name")))
                .build();
        return ResponseEntity.ok(brandService.create(req));
    }

    @PostMapping("/categories")
    public ResponseEntity<CategoryResponse> createCategory(@RequestBody Map<String, String> body) {
        CategoryRequest req = CategoryRequest.builder()
                .name(body.get("name"))
                .slug(toSlug(body.get("name")))
                .build();
        return ResponseEntity.ok(categoryService.create(req));
    }

    @PostMapping("/colors")
    public ResponseEntity<Color> createColor(@RequestBody Map<String, String> body) {
        Color color = Color.builder()
                .name(body.get("name"))
                .code(body.get("code"))
                .build();
        return ResponseEntity.ok(colorRepository.save(color));
    }

    @PostMapping("/sizes")
    public ResponseEntity<Size> createSize(@RequestBody Map<String, String> body) {
        Size size = Size.builder()
                .value(body.get("value"))
                .build();
        return ResponseEntity.ok(sizeRepository.save(size));
    }

    private String toSlug(String name) {
        if (name == null) return "";
        return name.toLowerCase()
                .replaceAll("[àáạảãâầấậẩẫăằắặẳẵ]", "a")
                .replaceAll("[èéẹẻẽêềếệểễ]", "e")
                .replaceAll("[ìíịỉĩ]", "i")
                .replaceAll("[òóọỏõôồốộổỗơờớợởỡ]", "o")
                .replaceAll("[ùúụủũưừứựửữ]", "u")
                .replaceAll("[đ]", "d")
                .replaceAll("[^a-z0-9\\s-]", "")
                .replaceAll("\\s+", "-").trim();
    }
}
