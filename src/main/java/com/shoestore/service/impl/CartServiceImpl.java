package com.shoestore.service.impl;

import com.shoestore.dto.request.CartItemRequest;
import com.shoestore.dto.response.CartItemResponse;
import com.shoestore.dto.response.CartResponse;
import com.shoestore.entity.*;
import com.shoestore.exception.ResourceNotFoundException;
import com.shoestore.repository.*;
import com.shoestore.service.CartService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CartServiceImpl implements CartService {

    private final CartRepository cartRepository;
    private final UserRepository userRepository;
    private final ProductVariantRepository variantRepository;

    @Override
    @Transactional
    public CartResponse getCartByUserId(Long userId) {
        Cart cart = getOrCreateCart(userId);
        return toResponse(cart);
    }

    @Override
    @Transactional
    public CartResponse addItem(Long userId, CartItemRequest request) {
        Cart cart = getOrCreateCart(userId);

        ProductVariant variant = variantRepository.findById(request.getProductVariantId())
                .orElseThrow(() -> new ResourceNotFoundException("Variant not found"));

        // Check stock
        if (variant.getStock() != null && variant.getStock() <= 0) {
            throw new IllegalStateException("Sản phẩm đã hết hàng");
        }

        Optional<CartItem> existing = cart.getItems().stream()
                .filter(i -> i.getProductVariant().getId().equals(variant.getId()))
                .findFirst();

        if (existing.isPresent()) {
            existing.get().setQuantity(existing.get().getQuantity() + request.getQuantity());
        } else {
            CartItem item = CartItem.builder()
                    .cart(cart)
                    .productVariant(variant)
                    .quantity(request.getQuantity())
                    .build();
            cart.getItems().add(item);
        }

        return toResponse(cartRepository.save(cart));
    }

    @Override
    @Transactional
    public CartResponse updateItem(Long userId, Long cartItemId, int quantity) {
        Cart cart = getOrCreateCart(userId);

        if (quantity <= 0) {
            cart.getItems().removeIf(i -> i.getId().equals(cartItemId));
        } else {
            cart.getItems().stream()
                    .filter(i -> i.getId().equals(cartItemId))
                    .findFirst()
                    .ifPresent(i -> i.setQuantity(quantity));
        }

        return toResponse(cartRepository.save(cart));
    }

    @Override
    @Transactional
    public CartResponse removeItem(Long userId, Long cartItemId) {
        Cart cart = getOrCreateCart(userId);
        cart.getItems().removeIf(i -> i.getId().equals(cartItemId));
        return toResponse(cartRepository.save(cart));
    }

    @Override
    @Transactional
    public void clearCart(Long userId) {
        cartRepository.findByUserId(userId).ifPresent(cart -> {
            cart.getItems().clear();
            cartRepository.save(cart);
        });
    }

    @Transactional
    private Cart getOrCreateCart(Long userId) {
        return cartRepository.findByUserId(userId).orElseGet(() -> {
            User user = userRepository.findById(userId)
                    .orElseThrow(() -> new ResourceNotFoundException("User not found: " + userId));
            Cart cart = Cart.builder()
                    .user(user)
                    .items(new ArrayList<>())
                    .build();
            return cartRepository.save(cart);
        });
    }

    private CartResponse toResponse(Cart cart) {
        List<CartItem> items = cart.getItems() == null ? List.of() : cart.getItems();

        List<CartItemResponse> itemResponses = items.stream().map(item -> {
            ProductVariant v = item.getProductVariant();
            Product p = v.getProduct();

            String imageUrl = null;
            if (p.getImages() != null && !p.getImages().isEmpty()) {
                imageUrl = p.getImages().stream()
                        .filter(i -> Boolean.TRUE.equals(i.getIsMain()))
                        .findFirst()
                        .map(ProductImage::getImageUrl)
                        .orElse(p.getImages().get(0).getImageUrl());
            }

            double price = (v.getPriceSale() != null && v.getPriceSale() > 0)
                    ? v.getPriceSale()
                    : (v.getPrice() != null ? v.getPrice() : 0.0);

            return CartItemResponse.builder()
                    .id(item.getId())
                    .productVariantId(v.getId())
                    .productName(p.getName())
                    .productSlug(p.getSlug())
                    .imageUrl(imageUrl)
                    .sizeName(v.getSize() != null ? v.getSize().getValue() : "N/A")
                    .colorName(v.getColor() != null ? v.getColor().getName() : "N/A")
                    .colorCode(v.getColor() != null ? v.getColor().getCode() : "#ccc")
                    .price(price)
                    .quantity(item.getQuantity())
                    .subtotal(price * item.getQuantity())
                    .build();
        }).collect(Collectors.toList());

        double total = itemResponses.stream().mapToDouble(CartItemResponse::getSubtotal).sum();
        int count = itemResponses.stream().mapToInt(CartItemResponse::getQuantity).sum();

        return CartResponse.builder()
                .id(cart.getId())
                .userId(cart.getUser() != null ? cart.getUser().getId() : null)
                .items(itemResponses)
                .totalPrice(total)
                .totalItems(count)
                .updatedAt(cart.getUpdatedAt())
                .build();
    }
}
