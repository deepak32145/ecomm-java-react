package com.example.ecommerce.service;

import com.example.ecommerce.model.Cart;
import com.example.ecommerce.model.CartItem;
import com.example.ecommerce.model.Product;
import com.example.ecommerce.model.User;
import com.example.ecommerce.repository.CartRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Optional;

@Service
public class CartService {

    private final CartRepository cartRepository;
    private final ProductService productService;
    private final UserService userService;

    public CartService(CartRepository cartRepository, ProductService productService, UserService userService) {
        this.cartRepository = cartRepository;
        this.productService = productService;
        this.userService = userService;
    }

    public Cart getCartForCurrentUser() {
        User user = userService.getCurrentUser().orElseThrow(() -> new IllegalStateException("Unauthorized"));
        return cartRepository.findByUserId(user.getId())
                .orElseGet(() -> {
                    Cart cart = new Cart();
                    cart.setUserId(user.getId());
                    return cartRepository.save(cart);
                });
    }

    public Cart addItem(String productId, int quantity) {
        Cart cart = getCartForCurrentUser();
        Product product = productService.getById(productId);
        if (product == null) {
            throw new IllegalArgumentException("Product not found");
        }
        CartItem existing = cart.getItems().stream()
                .filter(i -> i.getProductId().equals(productId))
                .findFirst().orElse(null);
        if (existing == null) {
            CartItem item = new CartItem();
            item.setProductId(productId);
            item.setQuantity(quantity);
            item.setPrice(product.getPrice());
            item.setMrp(product.getMrp());
            cart.getItems().add(item);
        } else {
            existing.setQuantity(existing.getQuantity() + quantity);
        }
        recalc(cart);
        return cartRepository.save(cart);
    }

    public Cart updateItem(String productId, int quantity) {
        Cart cart = getCartForCurrentUser();
        Optional<CartItem> optional = cart.getItems().stream().filter(i -> i.getProductId().equals(productId)).findFirst();
        if (optional.isEmpty()) {
            throw new IllegalArgumentException("Item not in cart");
        }
        CartItem item = optional.get();
        if (quantity <= 0) {
            cart.getItems().remove(item);
        } else {
            item.setQuantity(quantity);
        }
        recalc(cart);
        return cartRepository.save(cart);
    }

    public Cart removeItem(String productId) {
        Cart cart = getCartForCurrentUser();
        cart.getItems().removeIf(i -> i.getProductId().equals(productId));
        recalc(cart);
        return cartRepository.save(cart);
    }

    public void clearCartForCurrentUser() {
        User user = userService.getCurrentUser().orElseThrow(() -> new IllegalStateException("Unauthorized"));
        cartRepository.findByUserId(user.getId()).ifPresent(cart -> {
            cart.getItems().clear();
            recalc(cart);
            cartRepository.save(cart);
        });
    }

    private void recalc(Cart cart) {
        BigDecimal subtotal = BigDecimal.ZERO;
        for (CartItem item : cart.getItems()) {
            BigDecimal price = Optional.ofNullable(item.getPrice()).orElse(BigDecimal.ZERO);
            subtotal = subtotal.add(price.multiply(BigDecimal.valueOf(item.getQuantity())));
        }
        cart.setSubtotal(subtotal);
        cart.setDiscount(BigDecimal.ZERO);
        cart.setTax(BigDecimal.ZERO);
        cart.setDeliveryFee(BigDecimal.ZERO);
        cart.setTotal(subtotal);
    }
}
