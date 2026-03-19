package com.example.ecommerce.controller;

import com.example.ecommerce.model.Product;
import com.example.ecommerce.service.ProductService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/products")
public class ProductController {

    private final ProductService productService;

    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    @GetMapping
    public ResponseEntity<List<Product>> listAll() {
        return ResponseEntity.ok(productService.listAll());
    }

    @GetMapping("/search")
    public ResponseEntity<List<Product>> search(
            @RequestParam(value = "q", required = false) String query,
            @RequestParam(value = "category", required = false) String category,
            @RequestParam(value = "brand", required = false) String brand,
            @RequestParam(value = "minPrice", required = false) Double minPrice,
            @RequestParam(value = "maxPrice", required = false) Double maxPrice,
            @RequestParam(value = "sort", required = false) String sort
    ) {
        return ResponseEntity.ok(productService.search(
                query,
                category,
                brand,
                minPrice == null ? null : java.math.BigDecimal.valueOf(minPrice),
                maxPrice == null ? null : java.math.BigDecimal.valueOf(maxPrice),
                sort
        ));
    }

    @GetMapping("/category/{category}")
    public ResponseEntity<List<Product>> byCategory(@PathVariable String category) {
        return ResponseEntity.ok(productService.listByCategory(category));
    }

    @GetMapping("/{id}/recommendations")
    public ResponseEntity<List<Product>> recommendations(@PathVariable String id) {
        Product product = productService.getById(id);
        if (product == null) {
            return ResponseEntity.notFound().build();
        }
        // Simple recommendation: same category + different product
        List<Product> related = productService.search(
                null,
                product.getCategory(),
                product.getBrand(),
                null,
                null,
                null
        );
        return ResponseEntity.ok(related.stream().filter(p -> !p.getId().equals(id)).limit(8).toList());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Product> getById(@PathVariable String id) {
        Product product = productService.getById(id);
        if (product == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(product);
    }
}
