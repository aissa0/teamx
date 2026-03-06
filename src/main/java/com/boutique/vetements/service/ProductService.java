package com.boutique.vetements.service;

import com.boutique.vetements.model.Product;
import com.boutique.vetements.repository.CategoryRepository;
import com.boutique.vetements.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class ProductService {
    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;

    public List<Product> getLatestProducts() {
        return productRepository.findTop8ByActiveTrueOrderByCreatedAtDesc();
    }

    public Optional<Product> findBySlug(String slug) {
        return productRepository.findBySlug(slug);
    }

    public List<Product> findWithFilters(Long categoryId, BigDecimal minPrice, BigDecimal maxPrice, String search) {
        return productRepository.findWithFilters(categoryId, minPrice, maxPrice,
                (search != null && search.isBlank()) ? null : search);
    }

    public List<Product> findAll() {
        return productRepository.findAll();
    }

    public Optional<Product> findById(Long id) {
        return productRepository.findById(id);
    }

    public Product save(Product product) {
        return productRepository.save(product);
    }

    public void delete(Long id) {
        productRepository.deleteById(id);
    }
}
