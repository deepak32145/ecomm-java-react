package com.example.ecommerce.controller;

import com.example.ecommerce.dto.GuestCheckoutRequest;
import com.example.ecommerce.model.Order;
import com.example.ecommerce.service.OrderService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @GetMapping
    public ResponseEntity<List<Order>> getOrderHistory() {
        return ResponseEntity.ok(orderService.getOrderHistory());
    }

    @PostMapping
    public ResponseEntity<Order> placeOrder(@RequestParam(value = "paymentMethod", defaultValue = "CARD") String paymentMethod) {
        return ResponseEntity.ok(orderService.placeOrder(paymentMethod));
    }

    @PostMapping("/guest")
    public ResponseEntity<Order> placeGuestOrder(@RequestBody GuestCheckoutRequest request) {
        return ResponseEntity.ok(orderService.placeGuestOrder(request));
    }
}
