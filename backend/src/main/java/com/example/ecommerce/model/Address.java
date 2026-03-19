package com.example.ecommerce.model;

import lombok.Data;

@Data
public class Address {
    private String id;
    private String label; // e.g., "Home", "Office"
    private String line1;
    private String line2;
    private String city;
    private String state;
    private String postalCode;
    private String country;
    private boolean primary;
}
