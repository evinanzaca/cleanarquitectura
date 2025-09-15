package com.example.infrastructure.persistence;


import com.example.domain.entities.Product;
import com.example.domain.interfaces.ProductRepository;
import jakarta.enterprise.context.ApplicationScoped;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Collectors;


@ApplicationScoped
public class InMemoryProductRepository implements ProductRepository {


    private final Map<Long, Product> store = new ConcurrentHashMap<>();
    private final AtomicLong seq = new AtomicLong(0);


    @Override
    public Product save(Product p) {
        long id = seq.incrementAndGet();
        Product copy = new Product(id, p.getName(), p.getPrice(), p.getStock());
        store.put(id, copy);
        return copy;
    }


    @Override
    public Optional<Product> findById(Long id) {
        return Optional.ofNullable(store.get(id));
    }


    @Override
    public List<Product> findAll() {
        return store.values().stream()
                .sorted(Comparator.comparing(Product::getId))
                .collect(Collectors.toList());
    }


    @Override
    public Product update(Product p) {
        if (p.getId() == null || !store.containsKey(p.getId())) {
            throw new NoSuchElementException("Product not found: " + p.getId());
        }
        Product copy = new Product(p.getId(), p.getName(), p.getPrice(), p.getStock());
        store.put(p.getId(), copy);
        return copy;
    }


    @Override
    public void deleteById(Long id) {
        store.remove(id);
    }


    @Override
    public boolean existsByName(String name) {
        return store.values().stream()
                .anyMatch(prod -> prod.getName().equalsIgnoreCase(name));
    }
}