package com.shoestore.dto.response;

import lombok.*;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class OrderDetailResponse {
    private Long id;
    private Long productVariantId;
    private String productName;
    private String productSlug;
    private String imageUrl;
    private String sizeName;
    private String colorName;
    private Integer quantity;
    private Double price;
    private Double subtotal;
}
