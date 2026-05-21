package com.shoestore.controller;

import com.shoestore.dto.request.CartItemRequest;
import com.shoestore.dto.response.CartResponse;
import com.shoestore.service.BrandService;
import com.shoestore.service.CartService;
import com.shoestore.service.CategoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@Controller
@RequiredArgsConstructor
public class CartController {

    private final CartService cartService;
    private final BrandService brandService;
    private final CategoryService categoryService;
    private final com.shoestore.repository.UserRepository userRepository;

    @ModelAttribute
    public void addGlobals(Model model) {
        model.addAttribute("navBrands", brandService.findAll());
        model.addAttribute("categories", categoryService.findRootCategories());
    }

    @GetMapping("/cart")
    public String viewCart(@AuthenticationPrincipal UserDetails userDetails, Model model) {
        Long userId = getUserId(userDetails);
        model.addAttribute("cart", cartService.getCartByUserId(userId));
        return "client/cart";
    }

    @PostMapping("/cart/items/{itemId}")
    public String updateItemForm(@AuthenticationPrincipal UserDetails userDetails,
                                 @PathVariable Long itemId,
                                 @RequestParam int quantity) {
        Long userId = getUserId(userDetails);
        cartService.updateItem(userId, itemId, quantity);
        return "redirect:/cart";
    }

    @PostMapping("/cart/add")
    @ResponseBody
    public ResponseEntity<CartResponse> addToCart(
            @AuthenticationPrincipal UserDetails userDetails,
            @RequestBody CartItemRequest request) {
        Long userId = getUserId(userDetails);
        return ResponseEntity.ok(cartService.addItem(userId, request));
    }

    @PutMapping("/cart/items/{itemId}")
    @ResponseBody
    public ResponseEntity<CartResponse> updateItem(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable Long itemId,
            @RequestParam int quantity) {
        Long userId = getUserId(userDetails);
        return ResponseEntity.ok(cartService.updateItem(userId, itemId, quantity));
    }

    @DeleteMapping("/cart/items/{itemId}")
    @ResponseBody
    public ResponseEntity<Map<String, String>> removeItem(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable Long itemId) {
        Long userId = getUserId(userDetails);
        cartService.removeItem(userId, itemId);
        return ResponseEntity.ok(Map.of("message", "Đã xóa"));
    }

    private Long getUserId(UserDetails userDetails) {
        return userRepository.findByUsername(userDetails.getUsername())
                .orElseThrow(() -> new RuntimeException("User not found"))
                .getId();
    }
}
