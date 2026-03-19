package com.example.ecommerce.dto;

import com.example.ecommerce.model.Product;
import lombok.Data;

import java.util.List;

@Data
public class HomeFeedDto {
    private List<Product> trending;
    private List<Product> newArrivals;
    private List<Product> curatedCollections;
    private List<Product> recommended;
    private List<Product> recentlyViewed;
}
