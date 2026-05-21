package com.shoestore.service;

import com.shoestore.dto.request.CartItemRequest;
import com.shoestore.dto.response.CartResponse;

public interface CartService {
    CartResponse getCartByUserId(Long userId);
    CartResponse addItem(Long userId, CartItemRequest request);
    CartResponse updateItem(Long userId, Long cartItemId, int quantity);
    CartResponse removeItem(Long userId, Long cartItemId);
    void clearCart(Long userId);
}
