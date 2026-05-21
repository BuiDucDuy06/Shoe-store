package com.shoestore.service;

import com.shoestore.dto.request.CategoryRequest;
import com.shoestore.dto.response.CategoryResponse;
import java.util.List;

public interface CategoryService {
    List<CategoryResponse> findAll();
    List<CategoryResponse> findRootCategories();
    List<CategoryResponse> findChildren(Long parentId);
    CategoryResponse findById(Long id);
    CategoryResponse create(CategoryRequest request);
    CategoryResponse update(Long id, CategoryRequest request);
    void delete(Long id);
}
