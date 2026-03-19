package com.example.ecommerce.model;

import lombok.Data;

@Data
public class ProductVariant {
    private String sku;
    private String color;
    private String size;
    private int stock;
    private boolean available;
}
