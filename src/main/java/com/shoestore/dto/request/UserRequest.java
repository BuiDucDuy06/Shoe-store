package com.shoestore.dto.request;

import lombok.*;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class UserRequest {
    private String fullName;
    private String email;
    private String phone;
    private String address;
}
