package com.shoestore.service.impl;

import com.shoestore.dto.request.BrandRequest;
import com.shoestore.dto.response.BrandResponse;
import com.shoestore.entity.Brand;
import com.shoestore.exception.ResourceNotFoundException;
import com.shoestore.repository.BrandRepository;
import com.shoestore.service.BrandService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class BrandServiceImpl implements BrandService {

    private final BrandRepository brandRepository;

    @Override
    public List<BrandResponse> findAll() {
        return brandRepository.findAll().stream().map(this::toResponse).collect(Collectors.toList());
    }

    @Override
    public BrandResponse findById(Long id) {
        return toResponse(getOrThrow(id));
    }

    @Override
    public BrandResponse findBySlug(String slug) {
        return toResponse(brandRepository.findBySlug(slug)
                .orElseThrow(() -> new ResourceNotFoundException("Brand not found: " + slug)));
    }

    @Override
    @Transactional
    public BrandResponse create(BrandRequest request) {
        Brand brand = Brand.builder()
                .name(request.getName())
                .slug(request.getSlug() != null ? request.getSlug() : toSlug(request.getName()))
                .logo(request.getLogo())
                .build();
        return toResponse(brandRepository.save(brand));
    }

    @Override
    @Transactional
    public BrandResponse update(Long id, BrandRequest request) {
        Brand brand = getOrThrow(id);
        brand.setName(request.getName());
        brand.setSlug(request.getSlug() != null ? request.getSlug() : toSlug(request.getName()));
        brand.setLogo(request.getLogo());
        return toResponse(brandRepository.save(brand));
    }

    @Override
    @Transactional
    public void delete(Long id) {
        brandRepository.delete(getOrThrow(id));
    }

    private Brand getOrThrow(Long id) {
        return brandRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Brand not found with id: " + id));
    }

    private String toSlug(String name) {
        return name.toLowerCase().replaceAll("[^a-z0-9\\s-]", "").replaceAll("\\s+", "-");
    }

    private BrandResponse toResponse(Brand b) {
        return BrandResponse.builder()
                .id(b.getId()).name(b.getName()).slug(b.getSlug()).logo(b.getLogo())
                .build();
    }
}
