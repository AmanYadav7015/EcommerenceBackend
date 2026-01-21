package com.prithviraj.ecommerce.controller;

import com.prithviraj.ecommerce.model.Order;
import com.prithviraj.ecommerce.repository.OrderRepository;
import com.prithviraj.ecommerce.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.HashMap;

import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/analytics")
@RequiredArgsConstructor
public class AnalyticsController {

    private final OrderRepository orderRepository;
    private final ProductRepository productRepository;

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/sales")
    public Map<String, Object> sales() {
        List<Order> orders = orderRepository.findAll();
        double totalRevenue = orders.stream().mapToDouble(Order::getTotalAmount).sum();

        return Map.of(
                "totalOrders", orders.size(),
                "totalRevenue", totalRevenue
        );
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/top-products")
    public List<Map<String, Object>> topProducts(@RequestParam(defaultValue = "5") int limit) {
        List<Order> orders = orderRepository.findAll();

        Map<String, Integer> counts = new HashMap<>();
        orders.forEach(o -> o.getItems().forEach(i -> counts.merge(i.getProductId(), i.getQuantity(), Integer::sum)));

        return counts.entrySet().stream()
                .sorted((a, b) -> Integer.compare(b.getValue(), a.getValue()))
                .limit(limit)
                .map(e -> {
            Map<String, Object> m = new HashMap<>();
            m.put("productId", e.getKey());
            m.put("quantity", e.getValue());
            return m;
        })
                .collect(Collectors.toList());

    }
}
