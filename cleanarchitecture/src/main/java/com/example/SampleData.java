package com.example;

import com.example.infrastructure.repositories.ProductService;
import io.quarkus.runtime.Startup;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.annotation.PostConstruct;


import java.math.BigDecimal;


@ApplicationScoped
@Startup
public class SampleData {


    @Inject
    ProductService service;


    @PostConstruct
    void seed() {
        if (service.list().isEmpty()) {
            service.create("Notebook", new BigDecimal("12.50"), 50);
            service.create("Laptop", new BigDecimal("1200.99"), 10);
        }
    }
}
