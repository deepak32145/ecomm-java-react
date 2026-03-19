package com.example.ecommerce.controller;

import com.example.ecommerce.dto.HomeFeedDto;
import com.example.ecommerce.model.Product;
import com.example.ecommerce.service.ProductService;
import com.example.ecommerce.service.UserService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Collections;
import java.util.List;

@RestController
@RequestMapping("/api/home")
public class HomeController {

    private final ProductService productService;
    private final UserService userService;

    public HomeController(ProductService productService, UserService userService) {
        this.productService = productService;
        this.userService = userService;
    }

    @GetMapping
    public ResponseEntity<HomeFeedDto> getHomeFeed() {
        HomeFeedDto feed = new HomeFeedDto();

        feed.setTrending(productService.listTrending(8));
        feed.setNewArrivals(productService.listNewArrivals(8));

        // Curated collections are represented as a subset of new arrivals for now
        feed.setCuratedCollections(productService.listNewArrivals(6));

        // Recommend based on recently viewed products (if authenticated)
        List<String> viewedIds = userService.getCurrentUser()
                .map(u -> u.getRecentlyViewedProductIds())
                .orElse(Collections.emptyList());
        feed.setRecentlyViewed(productService.listByIds(viewedIds));

        // Top picks placeholder: use trending products for now
        feed.setRecommended(productService.listTrending(6));

        return ResponseEntity.ok(feed);
    }
}
