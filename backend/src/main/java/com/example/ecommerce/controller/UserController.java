package com.example.ecommerce.controller;

import com.example.ecommerce.dto.AddressRequest;
import com.example.ecommerce.dto.ProfileUpdateRequest;
import com.example.ecommerce.model.User;
import com.example.ecommerce.service.UserService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/me")
    public ResponseEntity<User> getMyProfile() {
        return userService.getCurrentUser()
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PutMapping("/me")
    public ResponseEntity<User> updateProfile(@Valid @RequestBody ProfileUpdateRequest request) {
        return ResponseEntity.ok(userService.updateProfile(request));
    }

    @PostMapping("/me/addresses")
    public ResponseEntity<User> addAddress(@Valid @RequestBody AddressRequest request) {
        return ResponseEntity.ok(userService.addAddress(request));
    }

    @PostMapping("/me/wishlist")
    public ResponseEntity<User> addToWishlist(@RequestParam("productId") String productId) {
        return ResponseEntity.ok(userService.addToWishlist(productId));
    }

    @DeleteMapping("/me/wishlist")
    public ResponseEntity<User> removeFromWishlist(@RequestParam("productId") String productId) {
        return ResponseEntity.ok(userService.removeFromWishlist(productId));
    }

    @PostMapping("/me/recently-viewed")
    public ResponseEntity<User> addRecentlyViewed(@RequestParam("productId") String productId) {
        return ResponseEntity.ok(userService.addRecentlyViewed(productId));
    }

    @GetMapping("/me/wishlist")
    public ResponseEntity<List<com.example.ecommerce.model.Product>> getWishlist() {
        return ResponseEntity.ok(userService.getWishlistProducts());
    }

    @GetMapping("/me/recently-viewed")
    public ResponseEntity<List<com.example.ecommerce.model.Product>> getRecentlyViewed() {
        return ResponseEntity.ok(userService.getRecentlyViewedProducts());
    }

    @GetMapping("/me/export")
    public ResponseEntity<User> exportProfile() {
        return userService.exportAccountData()
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/me")
    public ResponseEntity<Void> deleteAccount() {
        userService.deleteAccount();
        return ResponseEntity.noContent().build();
    }
}
