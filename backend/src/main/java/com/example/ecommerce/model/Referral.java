package com.example.ecommerce.model;

import lombok.Data;

@Data
public class Referral {
    private String code;
    private boolean used;
    private String referredBy;
}
