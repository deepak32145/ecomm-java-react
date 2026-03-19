package com.example.ecommerce.model;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class CartItem {
    private String productId;
    private String variantSku;
    private int quantity;
    private BigDecimal price;
    private BigDecimal mrp;
    private boolean savedForLater;
}
