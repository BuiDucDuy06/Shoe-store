package com.shoestore.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.*;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class ProductRequest {

    @NotBlank(message = "Product name is required")
    private String name;

    private String slug;

    private String description;

    @NotNull @Positive
    private Double price;

    private Double priceSale;

    @NotNull
    private Long brandId;

    @NotNull
    private Long categoryId;

    private String gender;
    private String ageGroup;

    private Boolean isHot = false;
    private Boolean isFeatured = false;
    private Boolean isSale = false;

    private String status;
}
