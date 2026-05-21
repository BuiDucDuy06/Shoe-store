package com.shoestore.service;

import com.shoestore.dto.request.RegisterRequest;
import com.shoestore.dto.request.UserRequest;
import com.shoestore.dto.response.UserResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface UserService {
    Page<UserResponse> findAll(Pageable pageable);
    UserResponse findById(Long id);
    UserResponse findByUsername(String username);
    UserResponse register(RegisterRequest request);
    UserResponse update(Long id, UserRequest request);
    void changeStatus(Long id, String status);
    void delete(Long id);
}
