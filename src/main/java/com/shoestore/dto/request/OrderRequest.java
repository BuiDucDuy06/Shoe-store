package com.shoestore.dto.request;

import jakarta.validation.constraints.NotNull;
import lombok.*;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class OrderRequest {
    @NotNull(message = "Payment method is required")
    private Long paymentMethodId;
    private String shippingAddress;
    private String note;
}
