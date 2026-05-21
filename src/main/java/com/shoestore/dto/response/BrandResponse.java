package com.shoestore.dto.response;

import lombok.*;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class BrandResponse {
    private Long id;
    private String name;
    private String slug;
    private String logo;
}
