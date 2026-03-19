package com.example.ecommerce.dto;

import lombok.Data;

import java.time.LocalDate;

@Data
public class ProfileUpdateRequest {
    private String name;
    private LocalDate dateOfBirth;
    private String gender;
}
