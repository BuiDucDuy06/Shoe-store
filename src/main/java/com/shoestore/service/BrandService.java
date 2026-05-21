package com.shoestore.service;

import com.shoestore.dto.request.BrandRequest;
import com.shoestore.dto.response.BrandResponse;
import java.util.List;

public interface BrandService {
    List<BrandResponse> findAll();
    BrandResponse findById(Long id);
    BrandResponse findBySlug(String slug);
    BrandResponse create(BrandRequest request);
    BrandResponse update(Long id, BrandRequest request);
    void delete(Long id);
}
