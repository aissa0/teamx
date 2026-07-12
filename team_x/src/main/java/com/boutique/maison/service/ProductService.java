package com.boutique.maison.service;

import com.boutique.maison.model.Product;
import com.boutique.maison.repository.ProductRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Service
@Transactional(readOnly = true)
public class ProductService {
    private final ProductRepository productRepository;

    public ProductService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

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
        return productRepository.findAllByOrderByCreatedAtDesc();
    }

    public Optional<Product> findById(Long id) {
        return productRepository.findById(id);
    }

    @Transactional
    public Product save(Product product) {
        return productRepository.save(product);
    }

    @Transactional
    public void delete(Long id) {
        productRepository.deleteById(id);
    }

    public List<Product> getRelatedProducts(Product product, int limit) {
        if (product.getCategory() == null) return List.of();
        List<Product> related = productRepository.findRelatedByCategory(product.getCategory().getId(), product.getId());
        return related.size() > limit ? related.subList(0, limit) : related;
    }
}
