package com.shoestore.dto.response;

import lombok.*;
import java.time.LocalDateTime;
import java.util.List;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class OrderResponse {
    private Long id;
    private Long userId;
    private String userFullName;
    private Double total;
    private String status;
    private String paymentMethodName;
    private String paymentMethodCode;
    private LocalDateTime createdAt;
    private List<OrderDetailResponse> orderDetails;
}
