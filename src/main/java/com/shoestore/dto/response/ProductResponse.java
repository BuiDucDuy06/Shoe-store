package com.shoestore.dto.response;

import lombok.*;
import java.time.LocalDateTime;
import java.util.List;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class ProductResponse {
    private Long id;
    private String name;
    private String slug;
    private String description;
    private Double price;
    private Double priceSale;
    private String brandName;
    private Long brandId;
    private String categoryName;
    private Long categoryId;
    private String gender;
    private String ageGroup;
    private Boolean isHot;
    private Boolean isFeatured;
    private Boolean isSale;
    private Integer viewCount;
    private String status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private List<ProductImageResponse> images;
    private List<ProductVariantResponse> variants;
}
