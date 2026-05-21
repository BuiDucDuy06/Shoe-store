package com.shoestore.service.impl;

import com.shoestore.dto.request.OrderRequest;
import com.shoestore.dto.response.OrderDetailResponse;
import com.shoestore.dto.response.OrderResponse;
import com.shoestore.entity.*;
import com.shoestore.exception.ResourceNotFoundException;
import com.shoestore.repository.*;
import com.shoestore.service.CartService;
import com.shoestore.service.OrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class OrderServiceImpl implements OrderService {

    private final OrderRepository orderRepository;
    private final CartRepository cartRepository;
    private final UserRepository userRepository;
    private final PaymentMethodRepository paymentMethodRepository;
    private final CartService cartService;

    @Override
    @Transactional(readOnly = true)
    public Page<OrderResponse> findAll(Pageable pageable) {
        return orderRepository.findAll(pageable).map(this::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<OrderResponse> findByUserId(Long userId, Pageable pageable) {
        return orderRepository.findByUserId(userId, pageable).map(this::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<OrderResponse> findByStatus(String status, Pageable pageable) {
        return orderRepository.findByStatus(status, pageable).map(this::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public OrderResponse findById(Long id) {
        return toResponse(getOrThrow(id));
    }

    @Override
    @Transactional
    public OrderResponse create(Long userId, OrderRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        Cart cart = cartRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Giỏ hàng trống, không thể đặt hàng"));

        if (cart.getItems() == null || cart.getItems().isEmpty()) {
            throw new IllegalStateException("Giỏ hàng trống, không thể đặt hàng");
        }

        PaymentMethod paymentMethod = paymentMethodRepository.findById(request.getPaymentMethodId())
                .orElseThrow(() -> new ResourceNotFoundException("Phương thức thanh toán không tồn tại"));

        Order order = Order.builder()
                .user(user)
                .paymentMethod(paymentMethod)
                .status("PENDING")
                .orderDetails(new ArrayList<>())
                .build();

        List<OrderDetail> details = cart.getItems().stream().map(item -> {
            ProductVariant v = item.getProductVariant();
            double price = (v.getPriceSale() != null && v.getPriceSale() > 0)
                    ? v.getPriceSale() : v.getPrice();
            return OrderDetail.builder()
                    .order(order)
                    .productVariant(v)
                    .quantity(item.getQuantity())
                    .price(price)
                    .build();
        }).collect(Collectors.toList());

        double total = details.stream()
                .mapToDouble(d -> d.getPrice() * d.getQuantity())
                .sum();

        order.setTotal(total);
        order.setOrderDetails(details);

        Order saved = orderRepository.save(order);
        cartService.clearCart(userId);
        return toResponse(saved);
    }

    @Override
    @Transactional
    public OrderResponse updateStatus(Long id, String status) {
        Order order = getOrThrow(id);
        order.setStatus(status);
        return toResponse(orderRepository.save(order));
    }

    @Override
    @Transactional
    public void cancel(Long id, Long userId) {
        Order order = getOrThrow(id);
        if (!order.getUser().getId().equals(userId)) {
            throw new IllegalStateException("Bạn không có quyền huỷ đơn hàng này");
        }
        if (!"PENDING".equals(order.getStatus())) {
            throw new IllegalStateException("Chỉ có thể huỷ đơn hàng đang chờ xử lý");
        }
        order.setStatus("CANCELLED");
        orderRepository.save(order);
    }

    private Order getOrThrow(Long id) {
        return orderRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy đơn hàng: " + id));
    }

    private OrderResponse toResponse(Order o) {
        List<OrderDetailResponse> details = (o.getOrderDetails() == null) ? List.of() :
                o.getOrderDetails().stream().map(d -> {
                    ProductVariant v = d.getProductVariant();
                    Product p = v.getProduct();

                    String imageUrl = null;
                    if (p.getImages() != null && !p.getImages().isEmpty()) {
                        imageUrl = p.getImages().stream()
                                .filter(i -> Boolean.TRUE.equals(i.getIsMain()))
                                .findFirst()
                                .map(ProductImage::getImageUrl)
                                .orElse(p.getImages().get(0).getImageUrl());
                    }

                    return OrderDetailResponse.builder()
                            .id(d.getId())
                            .productVariantId(v.getId())
                            .productName(p.getName())
                            .productSlug(p.getSlug())
                            .imageUrl(imageUrl)
                            .sizeName(v.getSize() != null ? v.getSize().getValue() : "N/A")
                            .colorName(v.getColor() != null ? v.getColor().getName() : "N/A")
                            .quantity(d.getQuantity())
                            .price(d.getPrice())
                            .subtotal(d.getPrice() * d.getQuantity())
                            .build();
                }).collect(Collectors.toList());

        return OrderResponse.builder()
                .id(o.getId())
                .userId(o.getUser() != null ? o.getUser().getId() : null)
                .userFullName(o.getUser() != null ? o.getUser().getFullName() : "N/A")
                .total(o.getTotal())
                .status(o.getStatus())
                .paymentMethodName(o.getPaymentMethod() != null ? o.getPaymentMethod().getName() : "N/A")
                .paymentMethodCode(o.getPaymentMethod() != null ? o.getPaymentMethod().getCode() : "N/A")
                .createdAt(o.getCreatedAt())
                .orderDetails(details)
                .build();
    }
}
