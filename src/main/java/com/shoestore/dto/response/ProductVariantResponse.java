package com.shoestore.dto.response;

import lombok.*;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class ProductVariantResponse {
    private Long id;
    private String sizeName;
    private Long sizeId;
    private String colorName;
    private String colorCode;
    private Long colorId;
    private Double price;
    private Double priceSale;
    private Integer stock;
    private Integer sold;
    private String sku;
}
