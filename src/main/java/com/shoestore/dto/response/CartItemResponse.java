package com.shoestore.dto.response;

import lombok.*;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class CartItemResponse {
    private Long id;
    private Long productVariantId;
    private String productName;
    private String productSlug;
    private String imageUrl;
    private String sizeName;
    private String colorName;
    private String colorCode;
    private Double price;
    private Integer quantity;
    private Double subtotal;
}
