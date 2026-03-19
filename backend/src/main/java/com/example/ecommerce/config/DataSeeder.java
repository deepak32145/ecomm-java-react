package com.example.ecommerce.config;

import com.example.ecommerce.model.Product;
import com.example.ecommerce.model.ProductVariant;
import com.example.ecommerce.service.ProductService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.math.BigDecimal;
import java.util.List;

@Configuration
public class DataSeeder {

    @Bean
    CommandLineRunner seedData(ProductService productService) {
        return args -> {
            if (!productService.listAll().isEmpty()) {
                return;
            }

            Product p1 = new Product();
            p1.setName("Classic Men’s T-Shirt");
            p1.setBrand("Everyday Co.");
            p1.setCategory("Men");
            p1.setSubCategory("T-Shirts");
            p1.setDescription("A soft, comfortable t-shirt for everyday wear.");
            p1.setPrice(BigDecimal.valueOf(799));
            p1.setMrp(BigDecimal.valueOf(1299));
            p1.setDiscountPercent(38);
            p1.setImageUrls(List.of("https://via.placeholder.com/400x500?text=Men+T-Shirt"));
            p1.setNewArrival(true);
            p1.setTrending(true);
            p1.setInStock(true);
            p1.setVariants(List.of(createVariant("M", "Black", 20), createVariant("L", "Black", 14)));

            Product p2 = new Product();
            p2.setName("Women's Denim Jacket");
            p2.setBrand("UrbanLuxe");
            p2.setCategory("Women");
            p2.setSubCategory("Jackets");
            p2.setDescription("Layer up in style with this comfortable denim jacket.");
            p2.setPrice(BigDecimal.valueOf(2199));
            p2.setMrp(BigDecimal.valueOf(2999));
            p2.setDiscountPercent(26);
            p2.setImageUrls(List.of("https://via.placeholder.com/400x500?text=Denim+Jacket"));
            p2.setNewArrival(true);
            p2.setInStock(true);
            p2.setVariants(List.of(createVariant("S", "Blue", 10), createVariant("M", "Blue", 5)));

            productService.save(p1);
            productService.save(p2);
        };
    }

    private ProductVariant createVariant(String size, String color, int stock) {
        ProductVariant variant = new ProductVariant();
        variant.setSku(size + "-" + color + "-" + System.currentTimeMillis());
        variant.setSize(size);
        variant.setColor(color);
        variant.setStock(stock);
        variant.setAvailable(stock > 0);
        return variant;
    }
}
