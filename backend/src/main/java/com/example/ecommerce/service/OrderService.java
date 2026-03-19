package com.example.ecommerce.service;

import com.example.ecommerce.dto.GuestCheckoutRequest;
import com.example.ecommerce.model.Cart;
import com.example.ecommerce.model.Order;
import com.example.ecommerce.model.User;
import com.example.ecommerce.repository.OrderRepository;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
public class OrderService {

    private final OrderRepository orderRepository;
    private final CartService cartService;
    private final UserService userService;
    private final ProductService productService;

    public OrderService(OrderRepository orderRepository, CartService cartService, UserService userService, ProductService productService) {
        this.orderRepository = orderRepository;
        this.cartService = cartService;
        this.userService = userService;
        this.productService = productService;
    }

    public Order placeOrder(String paymentMethod) {
        User user = userService.getCurrentUser().orElseThrow(() -> new IllegalStateException("Unauthorized"));
        Cart cart = cartService.getCartForCurrentUser();

        Order order = new Order();
        order.setUserId(user.getId());
        order.setOrderNumber(UUID.randomUUID().toString());
        order.setCreatedAt(Instant.now());
        order.setItems(cart.getItems());
        order.setSubtotal(cart.getSubtotal());
        order.setDiscount(cart.getDiscount());
        order.setTax(cart.getTax());
        order.setDeliveryFee(cart.getDeliveryFee());
        order.setTotal(cart.getTotal());
        order.setPaymentMethod(paymentMethod);
        order.setPaymentStatus("PENDING");
        order.setStatus("PLACED");

        // Optionally attach address from user
        if (!user.getAddresses().isEmpty()) {
            order.setDeliveryAddress(user.getAddresses().get(0));
        }

        Order saved = orderRepository.save(order);

        // Clear cart after order placed
        cartService.clearCartForCurrentUser();

        return saved;
    }

    public Order placeGuestOrder(GuestCheckoutRequest request) {
        Order order = new Order();
        order.setGuestEmail(request.getEmail());
        order.setGuestName(request.getName());
        order.setOrderNumber(UUID.randomUUID().toString());
        order.setCreatedAt(Instant.now());

        // Enrich items with real pricing data
        request.getItems().forEach(item -> {
            var product = productService.getById(item.getProductId());
            if (product != null) {
                item.setPrice(product.getPrice());
                item.setMrp(product.getMrp());
            }
        });

        order.setItems(request.getItems());
        order.setSubtotal(request.getItems().stream()
                .map(i -> i.getPrice().multiply(java.math.BigDecimal.valueOf(i.getQuantity())))
                .reduce(java.math.BigDecimal.ZERO, java.math.BigDecimal::add));
        order.setDiscount(java.math.BigDecimal.ZERO);
        order.setTax(java.math.BigDecimal.ZERO);
        order.setDeliveryFee(java.math.BigDecimal.ZERO);
        order.setTotal(order.getSubtotal());
        order.setPaymentMethod(request.getPaymentMethod());
        order.setPaymentStatus("PENDING");
        order.setStatus("PLACED");
        order.setDeliveryAddress(request.getShippingAddress());

        return orderRepository.save(order);
    }

    public List<Order> getOrderHistory() {
        User user = userService.getCurrentUser().orElseThrow(() -> new IllegalStateException("Unauthorized"));
        return orderRepository.findByUserId(user.getId());
    }
}
