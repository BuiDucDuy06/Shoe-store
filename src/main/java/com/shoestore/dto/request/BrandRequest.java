package com.shoestore.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.*;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class BrandRequest {
    @NotBlank(message = "Brand name is required")
    private String name;
    private String slug;
    private String logo;
}
