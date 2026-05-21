package com.shoestore.service;

import com.shoestore.dto.request.ProductRequest;
import com.shoestore.dto.response.ProductResponse;
import com.shoestore.entity.Product;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import java.util.List;

public interface ProductService {
    Page<ProductResponse> findAll(Pageable pageable);
    Page<ProductResponse> findByStatus(String status, Pageable pageable);
    Page<ProductResponse> findByCategory(Long categoryId, Pageable pageable);
    Page<ProductResponse> findByBrand(Long brandId, Pageable pageable);
    Page<ProductResponse> search(String keyword, Pageable pageable);
    ProductResponse findById(Long id);
    ProductResponse findBySlug(String slug);
    List<ProductResponse> findHotProducts();
    List<ProductResponse> findFeaturedProducts();
    List<ProductResponse> findSaleProducts();
    ProductResponse create(ProductRequest request);
    ProductResponse update(Long id, ProductRequest request);
    void delete(Long id);
    void incrementViewCount(Long id);
}
