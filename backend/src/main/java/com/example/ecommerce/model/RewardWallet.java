package com.example.ecommerce.model;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class RewardWallet {
    private BigDecimal balance = BigDecimal.ZERO;
    private int points = 0;
}
