package com.example.infrastructure.repositories;

import com.example.domain.entities.Product;
import com.example.domain.interfaces.ProductRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.BadRequestException;
import jakarta.ws.rs.NotFoundException;

import java.math.BigDecimal;
import java.util.List;


@ApplicationScoped
public class ProductService {


    @Inject
    ProductRepository repository;


    public Product create(String name, BigDecimal price, Integer stock) {
        validate(name, price, stock);
        if (repository.existsByName(name)) {
            throw new BadRequestException("Product name already exists");
        }
        return repository.save(Product.create(name, price, stock));
    }


    public List<Product> list() {
        return repository.findAll();
    }


    public Product get(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new NotFoundException("Product not found: " + id));
    }


    public Product update(Long id, String name, BigDecimal price, Integer stock) {
        validate(name, price, stock);
        Product existing = get(id);
// (opcional) validar nombre único si cambia
        if (!existing.getName().equalsIgnoreCase(name) && repository.existsByName(name)) {
            throw new BadRequestException("Product name already exists");
        }
        existing.setName(name);
        existing.setPrice(price);
        existing.setStock(stock);
        return repository.update(existing);
    }


    public void delete(Long id) {
        get(id); // asegura 404 si no existe
        repository.deleteById(id);
    }


    private void validate(String name, BigDecimal price, Integer stock) {
        if (name == null || name.isBlank()) throw new BadRequestException("nombre es requerido");
        if (price == null || price.signum() < 0) throw new BadRequestException("precio debe de ser >= 0");
        if (stock == null || stock < 0) throw new BadRequestException("stock debe de ser >= 0");
    }
}