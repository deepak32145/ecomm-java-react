package com.example.ecommerce.service;

import com.example.ecommerce.dto.AddressRequest;
import com.example.ecommerce.dto.ProfileUpdateRequest;
import com.example.ecommerce.model.Address;
import com.example.ecommerce.model.User;
import com.example.ecommerce.repository.UserRepository;
import com.example.ecommerce.service.ProductService;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final ProductService productService;

    public UserService(UserRepository userRepository, ProductService productService) {
        this.userRepository = userRepository;
        this.productService = productService;
    }

    public Optional<User> getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()) {
            return Optional.empty();
        }
        String email = authentication.getName();
        return userRepository.findByEmail(email);
    }

    public User updateProfile(ProfileUpdateRequest request) {
        User user = getCurrentUser().orElseThrow(() -> new IllegalStateException("User not authenticated"));
        if (request.getName() != null) {
            user.setName(request.getName());
        }
        if (request.getDateOfBirth() != null) {
            user.setDateOfBirth(request.getDateOfBirth());
        }
        if (request.getGender() != null) {
            user.setGender(request.getGender());
        }
        return userRepository.save(user);
    }

    public User addAddress(AddressRequest request) {
        User user = getCurrentUser().orElseThrow(() -> new IllegalStateException("User not authenticated"));

        Address address = new Address();
        address.setId(UUID.randomUUID().toString());
        address.setLabel(request.getLabel());
        address.setLine1(request.getLine1());
        address.setLine2(request.getLine2());
        address.setCity(request.getCity());
        address.setState(request.getState());
        address.setPostalCode(request.getPostalCode());
        address.setCountry(request.getCountry());
        address.setPrimary(request.isPrimary());

        if (request.isPrimary()) {
            user.getAddresses().forEach(a -> a.setPrimary(false));
        }

        user.getAddresses().add(address);
        return userRepository.save(user);
    }

    public User addToWishlist(String productId) {
        User user = getCurrentUser().orElseThrow(() -> new IllegalStateException("User not authenticated"));
        if (!user.getWishlistProductIds().contains(productId)) {
            user.getWishlistProductIds().add(productId);
            userRepository.save(user);
        }
        return user;
    }

    public User removeFromWishlist(String productId) {
        User user = getCurrentUser().orElseThrow(() -> new IllegalStateException("User not authenticated"));
        user.getWishlistProductIds().remove(productId);
        return userRepository.save(user);
    }

    public List<com.example.ecommerce.model.Product> getWishlistProducts() {
        User user = getCurrentUser().orElseThrow(() -> new IllegalStateException("User not authenticated"));
        return productService.listByIds(user.getWishlistProductIds());
    }

    public User addRecentlyViewed(String productId) {
        User user = getCurrentUser().orElseThrow(() -> new IllegalStateException("User not authenticated"));
        user.getRecentlyViewedProductIds().remove(productId);
        user.getRecentlyViewedProductIds().add(0, productId);
        if (user.getRecentlyViewedProductIds().size() > 20) {
            user.getRecentlyViewedProductIds().subList(20, user.getRecentlyViewedProductIds().size()).clear();
        }
        return userRepository.save(user);
    }

    public List<com.example.ecommerce.model.Product> getRecentlyViewedProducts() {
        User user = getCurrentUser().orElseThrow(() -> new IllegalStateException("User not authenticated"));
        return productService.listByIds(user.getRecentlyViewedProductIds());
    }

    public void deleteAccount() {
        User user = getCurrentUser().orElseThrow(() -> new IllegalStateException("User not authenticated"));
        user.setDeleted(true);
        userRepository.save(user);
    }

    public Optional<User> exportAccountData() {
        return getCurrentUser();
    }
}
