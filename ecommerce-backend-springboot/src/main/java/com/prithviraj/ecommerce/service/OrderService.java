package com.prithviraj.ecommerce.service;

import com.prithviraj.ecommerce.dto.CheckoutRequest;
import com.prithviraj.ecommerce.exception.BadRequestException;
import com.prithviraj.ecommerce.exception.NotFoundException;
import com.prithviraj.ecommerce.model.*;
import com.prithviraj.ecommerce.repository.CartRepository;
import com.prithviraj.ecommerce.repository.OrderRepository;
import com.prithviraj.ecommerce.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class OrderService {

    private final CartRepository cartRepository;
    private final ProductRepository productRepository;
    private final OrderRepository orderRepository;

    public Order checkout(String userId, CheckoutRequest req) {
        Cart cart = cartRepository.findByUserId(userId)
                .orElseThrow(() -> new BadRequestException("Cart is empty"));

        if (cart.getItems().isEmpty()) {
            throw new BadRequestException("Cart is empty");
        }

        List<OrderItem> orderItems = new ArrayList<>();
        double total = 0;

        for (CartItem ci : cart.getItems()) {
            Product p = productRepository.findById(ci.getProductId())
                    .orElseThrow(() -> new NotFoundException("Product not found in cart"));

            if (p.getStock() < ci.getQuantity()) {
                throw new BadRequestException("Not enough stock for product: " + p.getName());
            }

            p.setStock(p.getStock() - ci.getQuantity());
            productRepository.save(p);

            orderItems.add(OrderItem.builder()
                    .productId(p.getId())
                    .name(p.getName())
                    .price(p.getPrice())
                    .quantity(ci.getQuantity())
                    .build());

            total += p.getPrice() * ci.getQuantity();
        }

        Order order = Order.builder()
                .userId(userId)
                .items(orderItems)
                .totalAmount(total)
                .status("CREATED")
                .createdAt(Instant.now())
                .build();

        // Clear cart
        cart.getItems().clear();
        cartRepository.save(cart);

        return orderRepository.save(order);
    }

    public List<Order> myOrders(String userId) {
        return orderRepository.findByUserId(userId);
    }

    public Order getById(String id) {
        return orderRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Order not found"));
    }
}
