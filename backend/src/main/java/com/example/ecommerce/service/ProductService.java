package com.example.ecommerce.service;

import com.example.ecommerce.model.Product;
import com.example.ecommerce.repository.ProductRepository;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Service
public class ProductService {

    private final ProductRepository productRepository;
    private final MongoTemplate mongoTemplate;

    public ProductService(ProductRepository productRepository, MongoTemplate mongoTemplate) {
        this.productRepository = productRepository;
        this.mongoTemplate = mongoTemplate;
    }

    public List<Product> listAll() {
        return productRepository.findAll();
    }

    public Product getById(String id) {
        return productRepository.findById(id).orElse(null);
    }

    public List<Product> listByIds(List<String> ids) {
        return ids == null || ids.isEmpty() ? new ArrayList<>() : productRepository.findByIdIn(ids);
    }

    public List<Product> search(String q, String category, String brand, BigDecimal minPrice, BigDecimal maxPrice, String sort) {
        Query query = new Query();
        List<Criteria> criteria = new ArrayList<>();

        if (q != null && !q.isBlank()) {
            criteria.add(Criteria.where("name").regex(".*" + q + ".*", "i"));
        }
        if (category != null && !category.isBlank()) {
            criteria.add(Criteria.where("category").is(category));
        }
        if (brand != null && !brand.isBlank()) {
            criteria.add(Criteria.where("brand").is(brand));
        }
        if (minPrice != null) {
            criteria.add(Criteria.where("price").gte(minPrice));
        }
        if (maxPrice != null) {
            criteria.add(Criteria.where("price").lte(maxPrice));
        }

        if (!criteria.isEmpty()) {
            query.addCriteria(new Criteria().andOperator(criteria.toArray(new Criteria[0])));
        }

        if (sort != null) {
            if (sort.equals("price_asc")) {
                query.with(Sort.by(Sort.Direction.ASC, "price"));
            } else if (sort.equals("price_desc")) {
                query.with(Sort.by(Sort.Direction.DESC, "price"));
            } else if (sort.equals("newest")) {
                query.with(Sort.by(Sort.Direction.DESC, "newArrival"));
            } else if (sort.equals("rating")) {
                query.with(Sort.by(Sort.Direction.DESC, "ratingAverage"));
            }
        }

        return mongoTemplate.find(query, Product.class);
    }

    public List<Product> listByCategory(String category) {
        return productRepository.findByCategory(category);
    }

    public List<Product> listTrending(int limit) {
        return listByFlag("trending", limit);
    }

    public List<Product> listNewArrivals(int limit) {
        return listByFlag("newArrival", limit);
    }

    public List<Product> listByFlag(String fieldName, int limit) {
        Query query = new Query(Criteria.where(fieldName).is(true));
        query.limit(limit);
        return mongoTemplate.find(query, Product.class);
    }

    public Product save(Product product) {
        return productRepository.save(product);
    }
}
