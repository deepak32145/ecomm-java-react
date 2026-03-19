package com.example.ecommerce.controller;

import com.example.ecommerce.model.Cart;
import com.example.ecommerce.service.CartService;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/cart")
@Validated
public class CartController {

    private final CartService cartService;

    public CartController(CartService cartService) {
        this.cartService = cartService;
    }

    @GetMapping
    public ResponseEntity<Cart> getCart() {
        return ResponseEntity.ok(cartService.getCartForCurrentUser());
    }

    @PostMapping("/items")
    public ResponseEntity<Cart> addItem(@RequestParam("productId") @NotBlank String productId,
                                        @RequestParam("quantity") @Min(1) int quantity) {
        return ResponseEntity.ok(cartService.addItem(productId, quantity));
    }

    @PutMapping("/items")
    public ResponseEntity<Cart> updateItem(@RequestParam("productId") @NotBlank String productId,
                                           @RequestParam("quantity") @Min(0) int quantity) {
        return ResponseEntity.ok(cartService.updateItem(productId, quantity));
    }

    @DeleteMapping("/items")
    public ResponseEntity<Cart> removeItem(@RequestParam("productId") @NotBlank String productId) {
        return ResponseEntity.ok(cartService.removeItem(productId));
    }
}
