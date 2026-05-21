package com.shoestore.service;

import com.shoestore.dto.request.OrderRequest;
import com.shoestore.dto.response.OrderResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface OrderService {
    Page<OrderResponse> findAll(Pageable pageable);
    Page<OrderResponse> findByUserId(Long userId, Pageable pageable);
    Page<OrderResponse> findByStatus(String status, Pageable pageable);
    OrderResponse findById(Long id);
    OrderResponse create(Long userId, OrderRequest request);
    OrderResponse updateStatus(Long id, String status);
    void cancel(Long id, Long userId);
}
