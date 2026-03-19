package com.example.ecommerce.model;

import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Data
@NoArgsConstructor
@Document(collection = "products")
public class Product {
    @Id
    private String id;

    private String name;
    private String brand;
    private String category;
    private String subCategory;
    private String description;
    private BigDecimal price;
    private BigDecimal mrp;
    private int discountPercent;

    private List<String> imageUrls = new ArrayList<>();
    private List<String> videoUrls = new ArrayList<>();

    private List<ProductVariant> variants = new ArrayList<>();

    private boolean featured;
    private boolean trending;
    private boolean newArrival;

    private int ratingCount;
    private double ratingAverage;

    private boolean inStock = true;
}
