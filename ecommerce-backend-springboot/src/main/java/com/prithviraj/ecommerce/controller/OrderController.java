package com.prithviraj.ecommerce.controller;

import com.prithviraj.ecommerce.dto.CheckoutRequest;
import com.prithviraj.ecommerce.model.Order;
import com.prithviraj.ecommerce.repository.UserRepository;
import com.prithviraj.ecommerce.service.OrderService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;
    private final UserRepository userRepository;

    @PostMapping("/checkout")
    public Order checkout(Authentication auth, @Valid @RequestBody CheckoutRequest req) {
        String username = auth.getName();
        String userId = userRepository.findByUsername(username).orElseThrow().getId();
        return orderService.checkout(userId, req);
    }

    @GetMapping("/me")
    public List<Order> myOrders(Authentication auth) {
        String username = auth.getName();
        String userId = userRepository.findByUsername(username).orElseThrow().getId();
        return orderService.myOrders(userId);
    }

    @GetMapping("/{id}")
    public Order getById(@PathVariable String id) {
        return orderService.getById(id);
    }
}
