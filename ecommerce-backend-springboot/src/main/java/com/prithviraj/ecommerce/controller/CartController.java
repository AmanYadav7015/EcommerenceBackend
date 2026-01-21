package com.prithviraj.ecommerce.controller;

import com.prithviraj.ecommerce.dto.CartAddRequest;
import com.prithviraj.ecommerce.dto.CartRemoveRequest;
import com.prithviraj.ecommerce.model.Cart;
import com.prithviraj.ecommerce.repository.UserRepository;
import com.prithviraj.ecommerce.service.CartService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/cart")
@RequiredArgsConstructor
public class CartController {

    private final CartService cartService;
    private final UserRepository userRepository;

    @GetMapping("/me")
    public Cart myCart(Authentication auth) {
        String username = auth.getName();
        String userId = userRepository.findByUsername(username).orElseThrow().getId();
        return cartService.getMyCart(userId);
    }

    @PostMapping("/add")
    public Cart add(Authentication auth, @Valid @RequestBody CartAddRequest req) {
        String username = auth.getName();
        String userId = userRepository.findByUsername(username).orElseThrow().getId();
        return cartService.addToCart(userId, req);
    }

    @PostMapping("/remove")
    public Cart remove(Authentication auth, @Valid @RequestBody CartRemoveRequest req) {
        String username = auth.getName();
        String userId = userRepository.findByUsername(username).orElseThrow().getId();
        return cartService.removeFromCart(userId, req);
    }
}
