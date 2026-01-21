package com.prithviraj.ecommerce.service;

import com.prithviraj.ecommerce.dto.CartAddRequest;
import com.prithviraj.ecommerce.dto.CartRemoveRequest;
import com.prithviraj.ecommerce.exception.NotFoundException;
import com.prithviraj.ecommerce.model.Cart;
import com.prithviraj.ecommerce.model.CartItem;
import com.prithviraj.ecommerce.model.Product;
import com.prithviraj.ecommerce.repository.CartRepository;
import com.prithviraj.ecommerce.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class CartService {

    private final CartRepository cartRepository;
    private final ProductRepository productRepository;

    public Cart getMyCart(String userId) {
        return cartRepository.findByUserId(userId)
                .orElseGet(() -> cartRepository.save(Cart.builder()
                        .userId(userId)
                        .items(new java.util.ArrayList<>())
                        .updatedAt(Instant.now())
                        .build()));
    }


    public Cart addToCart(String userId, CartAddRequest req) {
        if (req.getQuantity() <= 0) {
            throw new IllegalArgumentException("Quantity must be greater than 0");
        }

        Product product = productRepository.findById(req.getProductId())
                .orElseThrow(() -> new NotFoundException("Product not found"));

        Cart cart = getMyCart(userId);

        Optional<CartItem> existing = cart.getItems().stream()
                .filter(i -> i.getProductId().equals(product.getId()))
                .findFirst();

        if (existing.isPresent()) {
            existing.get().setQuantity(existing.get().getQuantity() + req.getQuantity());
        } else {
            cart.getItems().add(CartItem.builder()
                    .productId(product.getId())
                    .quantity(req.getQuantity())
                    .build());
        }

        cart.setUpdatedAt(Instant.now());
        return cartRepository.save(cart);
    }

    public Cart removeFromCart(String userId, CartRemoveRequest req) {
        Cart cart = getMyCart(userId);
        cart.getItems().removeIf(i -> i.getProductId().equals(req.getProductId()));
        cart.setUpdatedAt(Instant.now());
        return cartRepository.save(cart);
    }
}
