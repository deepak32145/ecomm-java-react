package com.example.ecommerce.model;

import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Data
@NoArgsConstructor
@Document(collection = "users")
public class User {
    @Id
    private String id;

    private String email;
    private String phone;
    private String password;

    // Social login IDs (Google, Facebook, Apple)
    private String googleId;
    private String facebookId;
    private String appleId;

    private String name;
    private LocalDate dateOfBirth;
    private String gender;

    private Set<String> roles = new HashSet<>();

    private List<Address> addresses = new ArrayList<>();
    private List<String> wishlistProductIds = new ArrayList<>();
    private List<String> recentlyViewedProductIds = new ArrayList<>();

    private RewardWallet rewardWallet = new RewardWallet();
    private Referral referral = new Referral();

    private boolean deleted = false;
}
