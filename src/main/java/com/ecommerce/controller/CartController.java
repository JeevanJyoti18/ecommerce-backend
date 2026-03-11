package com.ecommerce.controller;

import com.ecommerce.dto.CartDTO;
import com.ecommerce.service.CartService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/cart")
@RequiredArgsConstructor
public class CartController {

    private final CartService cartService;

    @GetMapping
    public ResponseEntity<CartDTO> getCart(Authentication authentication) {
        String email = authentication.getName();
        return ResponseEntity.ok(cartService.getCart(email));
    }

    @PostMapping("/add/{productId}")
    public ResponseEntity<CartDTO> addProductToCart(
            @PathVariable Long productId,
            @RequestParam(defaultValue = "1") Integer quantity,
            Authentication authentication
    ) {
        String email = authentication.getName();
        return ResponseEntity.ok(cartService.addProductToCart(email, productId, quantity));
    }

    @PutMapping("/update/{productId}")
    public ResponseEntity<CartDTO> updateCartItem(
            @PathVariable Long productId,
            @RequestParam Integer quantity,
            Authentication authentication
    ) {
        String email = authentication.getName();
        return ResponseEntity.ok(cartService.updateCartItem(email, productId, quantity));
    }

    @DeleteMapping("/remove/{productId}")
    public ResponseEntity<CartDTO> removeProductFromCart(
            @PathVariable Long productId,
            Authentication authentication
    ) {
        String email = authentication.getName();
        return ResponseEntity.ok(cartService.removeProductFromCart(email, productId));
    }
}
