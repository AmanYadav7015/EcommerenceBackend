package com.prithviraj.ecommerce.service;

import com.prithviraj.ecommerce.dto.ProductRequest;
import com.prithviraj.ecommerce.exception.NotFoundException;
import com.prithviraj.ecommerce.model.Product;
import com.prithviraj.ecommerce.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ProductService {

    private final ProductRepository productRepository;

    @CacheEvict(value = "products", allEntries = true)
    public Product create(ProductRequest req) {
        Product p = Product.builder()
                .name(req.getName())
                .description(req.getDescription())
                .price(req.getPrice())
                .stock(req.getStock())
                .createdAt(Instant.now())
                .updatedAt(Instant.now())
                .build();
        return productRepository.save(p);
    }

    @CacheEvict(value = "products", allEntries = true)
    public Product update(String id, ProductRequest req) {
        Product p = getById(id);
        p.setName(req.getName());
        p.setDescription(req.getDescription());
        p.setPrice(req.getPrice());
        p.setStock(req.getStock());
        p.setUpdatedAt(Instant.now());
        return productRepository.save(p);
    }

    @CacheEvict(value = "products", allEntries = true)
    public void delete(String id) {
        Product p = getById(id);
        productRepository.delete(p);
    }

    public Product getById(String id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Product not found"));
    }

    @Cacheable("products")
    public Page<Product> list(int page, int size, String sortBy, String direction,
                              Double minPrice, Double maxPrice, String search) {

        Sort sort = Sort.by(sortBy == null ? "createdAt" : sortBy);
        sort = "ASC".equalsIgnoreCase(direction) ? sort.ascending() : sort.descending();

        Pageable pageable = PageRequest.of(page, size, sort);

        // Basic filtering in-memory for simplicity (works for viva).
        Page<Product> all = productRepository.findAll(pageable);

        List<Product> filtered = all.getContent().stream()
                .filter(p -> minPrice == null || p.getPrice() >= minPrice)
                .filter(p -> maxPrice == null || p.getPrice() <= maxPrice)
                .filter(p -> search == null || search.isBlank() || p.getName().toLowerCase().contains(search.toLowerCase()))
                .toList();

        return new PageImpl<>(filtered, pageable, all.getTotalElements());
    }
}
