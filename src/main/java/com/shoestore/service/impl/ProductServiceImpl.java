package com.shoestore.service.impl;

import com.shoestore.dto.request.ProductRequest;
import com.shoestore.dto.response.ProductImageResponse;
import com.shoestore.dto.response.ProductResponse;
import com.shoestore.dto.response.ProductVariantResponse;
import com.shoestore.entity.Brand;
import com.shoestore.entity.Category;
import com.shoestore.entity.Product;
import com.shoestore.exception.ResourceNotFoundException;
import com.shoestore.repository.BrandRepository;
import com.shoestore.repository.CategoryRepository;
import com.shoestore.repository.ProductRepository;
import com.shoestore.service.ProductService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ProductServiceImpl implements ProductService {

    private final ProductRepository productRepository;
    private final BrandRepository brandRepository;
    private final CategoryRepository categoryRepository;

    @Override
    @Transactional(readOnly = true)
    public Page<ProductResponse> findAll(Pageable pageable) {
        return productRepository.findAll(pageable).map(this::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ProductResponse> findByStatus(String status, Pageable pageable) {
        return productRepository.findByStatus(status, pageable).map(this::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ProductResponse> findByCategory(Long categoryId, Pageable pageable) {
        return productRepository.findByCategoryId(categoryId, pageable).map(this::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ProductResponse> findByBrand(Long brandId, Pageable pageable) {
        return productRepository.findByBrandId(brandId, pageable).map(this::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ProductResponse> search(String keyword, Pageable pageable) {
        return productRepository.searchByKeyword(keyword, pageable).map(this::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public ProductResponse findById(Long id) {
        return toResponse(getProductOrThrow(id));
    }

    @Override
    @Transactional(readOnly = true)
    public ProductResponse findBySlug(String slug) {
        Product product = productRepository.findBySlug(slug)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found: " + slug));
        return toResponse(product);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProductResponse> findHotProducts() {
        return productRepository.findByIsHotTrue().stream()
                .map(this::toResponse).collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProductResponse> findFeaturedProducts() {
        return productRepository.findByIsFeaturedTrue().stream()
                .map(this::toResponse).collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProductResponse> findSaleProducts() {
        return productRepository.findByIsSaleTrue().stream()
                .map(this::toResponse).collect(Collectors.toList());
    }

    @Override
    @Transactional
    public ProductResponse create(ProductRequest request) {
        Brand brand = brandRepository.findById(request.getBrandId())
                .orElseThrow(() -> new ResourceNotFoundException("Brand not found"));
        Category category = categoryRepository.findById(request.getCategoryId())
                .orElseThrow(() -> new ResourceNotFoundException("Category not found"));

        // Check duplicate slug
        String slug = (request.getSlug() != null && !request.getSlug().isBlank())
                ? request.getSlug() : toSlug(request.getName());
        if (productRepository.findBySlug(slug).isPresent()) {
            slug = slug + "-" + System.currentTimeMillis();
        }

        Product product = Product.builder()
                .name(request.getName())
                .slug(slug)
                .description(request.getDescription())
                .price(request.getPrice())
                .priceSale(request.getPriceSale())
                .brand(brand)
                .category(category)
                .gender(request.getGender())
                .ageGroup(request.getAgeGroup())
                .isHot(Boolean.TRUE.equals(request.getIsHot()))
                .isFeatured(Boolean.TRUE.equals(request.getIsFeatured()))
                .isSale(Boolean.TRUE.equals(request.getIsSale()))
                .status(request.getStatus() != null ? request.getStatus() : "ACTIVE")
                .viewCount(0)
                .build();

        return toResponse(productRepository.save(product));
    }

    @Override
    @Transactional
    public ProductResponse update(Long id, ProductRequest request) {
        Product product = getProductOrThrow(id);
        Brand brand = brandRepository.findById(request.getBrandId())
                .orElseThrow(() -> new ResourceNotFoundException("Brand not found"));
        Category category = categoryRepository.findById(request.getCategoryId())
                .orElseThrow(() -> new ResourceNotFoundException("Category not found"));

        product.setName(request.getName());
        if (request.getSlug() != null && !request.getSlug().isBlank()) {
            product.setSlug(request.getSlug());
        }
        product.setDescription(request.getDescription());
        product.setPrice(request.getPrice());
        product.setPriceSale(request.getPriceSale());
        product.setBrand(brand);
        product.setCategory(category);
        product.setGender(request.getGender());
        product.setAgeGroup(request.getAgeGroup());
        product.setIsHot(Boolean.TRUE.equals(request.getIsHot()));
        product.setIsFeatured(Boolean.TRUE.equals(request.getIsFeatured()));
        product.setIsSale(Boolean.TRUE.equals(request.getIsSale()));
        product.setStatus(request.getStatus());

        return toResponse(productRepository.save(product));
    }

    @Override
    @Transactional
    public void delete(Long id) {
        productRepository.delete(getProductOrThrow(id));
    }

    @Override
    @Transactional
    public void incrementViewCount(Long id) {
        productRepository.findById(id).ifPresent(p -> {
            p.setViewCount(p.getViewCount() == null ? 1 : p.getViewCount() + 1);
            productRepository.save(p);
        });
    }

    private Product getProductOrThrow(Long id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found: " + id));
    }

    public String toSlug(String name) {
        if (name == null) return "";
        return name.toLowerCase()
                .replaceAll("[àáạảãâầấậẩẫăằắặẳẵ]", "a")
                .replaceAll("[èéẹẻẽêềếệểễ]", "e")
                .replaceAll("[ìíịỉĩ]", "i")
                .replaceAll("[òóọỏõôồốộổỗơờớợởỡ]", "o")
                .replaceAll("[ùúụủũưừứựửữ]", "u")
                .replaceAll("[ỳýỵỷỹ]", "y")
                .replaceAll("[đ]", "d")
                .replaceAll("[^a-z0-9\\s-]", "")
                .replaceAll("\\s+", "-")
                .replaceAll("-+", "-")
                .trim();
    }

    private ProductResponse toResponse(Product p) {
        List<ProductImageResponse> images = (p.getImages() == null) ? List.of() :
                p.getImages().stream().map(img -> ProductImageResponse.builder()
                        .id(img.getId())
                        .imageUrl(img.getImageUrl())
                        .isMain(img.getIsMain())
                        .build()).collect(Collectors.toList());

        List<ProductVariantResponse> variants = (p.getVariants() == null) ? List.of() :
                p.getVariants().stream().map(v -> ProductVariantResponse.builder()
                        .id(v.getId())
                        .sizeId(v.getSize() != null ? v.getSize().getId() : null)
                        .sizeName(v.getSize() != null ? v.getSize().getValue() : null)
                        .colorId(v.getColor() != null ? v.getColor().getId() : null)
                        .colorName(v.getColor() != null ? v.getColor().getName() : null)
                        .colorCode(v.getColor() != null ? v.getColor().getCode() : null)
                        .price(v.getPrice())
                        .priceSale(v.getPriceSale())
                        .stock(v.getStock())
                        .sold(v.getSold())
                        .sku(v.getSku())
                        .build()).collect(Collectors.toList());

        return ProductResponse.builder()
                .id(p.getId())
                .name(p.getName())
                .slug(p.getSlug())
                .description(p.getDescription())
                .price(p.getPrice())
                .priceSale(p.getPriceSale())
                .brandId(p.getBrand() != null ? p.getBrand().getId() : null)
                .brandName(p.getBrand() != null ? p.getBrand().getName() : null)
                .categoryId(p.getCategory() != null ? p.getCategory().getId() : null)
                .categoryName(p.getCategory() != null ? p.getCategory().getName() : null)
                .gender(p.getGender())
                .ageGroup(p.getAgeGroup())
                .isHot(Boolean.TRUE.equals(p.getIsHot()))
                .isFeatured(Boolean.TRUE.equals(p.getIsFeatured()))
                .isSale(Boolean.TRUE.equals(p.getIsSale()))
                .viewCount(p.getViewCount() != null ? p.getViewCount() : 0)
                .status(p.getStatus())
                .createdAt(p.getCreatedAt())
                .updatedAt(p.getUpdatedAt())
                .images(images)
                .variants(variants)
                .build();
    }
}
