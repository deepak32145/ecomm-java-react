package com.example.ecommerce.dto;

import com.example.ecommerce.model.Address;
import com.example.ecommerce.model.CartItem;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

import java.util.List;

@Data
public class GuestCheckoutRequest {
    @Email
    @NotBlank
    private String email;

    @NotBlank
    private String name;

    @NotEmpty
    private List<CartItem> items;

    private Address shippingAddress;

    private String paymentMethod;
}
