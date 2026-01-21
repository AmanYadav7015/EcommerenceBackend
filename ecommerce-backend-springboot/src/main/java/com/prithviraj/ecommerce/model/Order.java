package com.prithviraj.ecommerce.model;

import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Document(collection = "orders")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Order {
    @Id
    private String id;

    private String userId;
    private List<OrderItem> items = new ArrayList<>();
    private double totalAmount;

    private String status; // CREATED, PAID, CANCELLED
    private Instant createdAt;
}
