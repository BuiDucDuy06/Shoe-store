package com.shoestore.service.impl;

import com.shoestore.dto.request.CategoryRequest;
import com.shoestore.dto.response.CategoryResponse;
import com.shoestore.entity.Category;
import com.shoestore.exception.ResourceNotFoundException;
import com.shoestore.repository.CategoryRepository;
import com.shoestore.service.CategoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CategoryServiceImpl implements CategoryService {

    private final CategoryRepository categoryRepository;

    @Override
    public List<CategoryResponse> findAll() {
        return categoryRepository.findAll().stream().map(this::toResponse).collect(Collectors.toList());
    }

    @Override
    public List<CategoryResponse> findRootCategories() {
        return categoryRepository.findByParentIsNull().stream().map(this::toResponse).collect(Collectors.toList());
    }

    @Override
    public List<CategoryResponse> findChildren(Long parentId) {
        return categoryRepository.findByParentId(parentId).stream().map(this::toResponse).collect(Collectors.toList());
    }

    @Override
    public CategoryResponse findById(Long id) {
        return toResponse(getOrThrow(id));
    }

    @Override
    @Transactional
    public CategoryResponse create(CategoryRequest request) {
        Category category = new Category();
        category.setName(request.getName());
        category.setSlug(request.getSlug() != null ? request.getSlug() : toSlug(request.getName()));
        if (request.getParentId() != null) {
            category.setParent(getOrThrow(request.getParentId()));
        }
        return toResponse(categoryRepository.save(category));
    }

    @Override
    @Transactional
    public CategoryResponse update(Long id, CategoryRequest request) {
        Category category = getOrThrow(id);
        category.setName(request.getName());
        category.setSlug(request.getSlug() != null ? request.getSlug() : toSlug(request.getName()));
        if (request.getParentId() != null) {
            category.setParent(getOrThrow(request.getParentId()));
        } else {
            category.setParent(null);
        }
        return toResponse(categoryRepository.save(category));
    }

    @Override
    @Transactional
    public void delete(Long id) {
        categoryRepository.delete(getOrThrow(id));
    }

    private Category getOrThrow(Long id) {
        return categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Category not found: " + id));
    }

    private String toSlug(String name) {
        return name.toLowerCase().replaceAll("[^a-z0-9\\s-]", "").replaceAll("\\s+", "-");
    }

    private CategoryResponse toResponse(Category c) {
        return CategoryResponse.builder()
                .id(c.getId())
                .name(c.getName())
                .slug(c.getSlug())
                .parentId(c.getParent() != null ? c.getParent().getId() : null)
                .parentName(c.getParent() != null ? c.getParent().getName() : null)
                .build();
    }
}
