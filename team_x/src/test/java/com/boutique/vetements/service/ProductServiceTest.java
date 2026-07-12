package com.boutique.vetements.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.boutique.maison.model.Product;
import com.boutique.maison.repository.ProductRepository;
import com.boutique.maison.service.ProductService;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProductServiceTest {

    @Mock
    private ProductRepository productRepository;

    @InjectMocks
    private ProductService productService;

    @Test
    void getLatestProducts_returnsTop8ActiveProducts() {
        List<Product> expected = List.of(new Product(), new Product());
        when(productRepository.findTop8ByActiveTrueOrderByCreatedAtDesc()).thenReturn(expected);

        List<Product> result = productService.getLatestProducts();

        assertThat(result).hasSize(2);
        verify(productRepository).findTop8ByActiveTrueOrderByCreatedAtDesc();
    }

    @Test
    void findBySlug_returnsProduct_whenFound() {
        Product product = new Product();
        product.setSlug("chemise-blanche");
        when(productRepository.findBySlug("chemise-blanche")).thenReturn(Optional.of(product));

        Optional<Product> result = productService.findBySlug("chemise-blanche");

        assertThat(result).isPresent();
        assertThat(result.get().getSlug()).isEqualTo("chemise-blanche");
    }

    @Test
    void findBySlug_returnsEmpty_whenNotFound() {
        when(productRepository.findBySlug("unknown")).thenReturn(Optional.empty());

        assertThat(productService.findBySlug("unknown")).isEmpty();
    }

    @Test
    void findWithFilters_passesNullForBlankSearch() {
        when(productRepository.findWithFilters(any(), any(), any(), isNull()))
                .thenReturn(List.of());

        productService.findWithFilters(null, null, null, "  ");

        verify(productRepository).findWithFilters(null, null, null, null);
    }

    @Test
    void findWithFilters_passesSearch_whenNotBlank() {
        when(productRepository.findWithFilters(any(), any(), any(), eq("chemise")))
                .thenReturn(List.of());

        productService.findWithFilters(null, null, null, "chemise");

        verify(productRepository).findWithFilters(null, null, null, "chemise");
    }

    @Test
    void findWithFilters_passesAllParameters() {
        when(productRepository.findWithFilters(1L, new BigDecimal("1000"), new BigDecimal("50000"), "robe"))
                .thenReturn(List.of());

        productService.findWithFilters(1L, new BigDecimal("1000"), new BigDecimal("50000"), "robe");

        verify(productRepository).findWithFilters(1L, new BigDecimal("1000"), new BigDecimal("50000"), "robe");
    }

    @Test
    void findAll_returnsAllProducts() {
        List<Product> all = List.of(new Product(), new Product(), new Product());
        when(productRepository.findAll()).thenReturn(all);

        assertThat(productService.findAll()).hasSize(3);
    }

    @Test
    void findById_returnsProduct_whenFound() {
        Product p = new Product();
        when(productRepository.findById(1L)).thenReturn(Optional.of(p));

        assertThat(productService.findById(1L)).isPresent();
    }

    @Test
    void findById_returnsEmpty_whenNotFound() {
        when(productRepository.findById(99L)).thenReturn(Optional.empty());

        assertThat(productService.findById(99L)).isEmpty();
    }

    @Test
    void save_delegatesToRepository() {
        Product product = new Product();
        product.setName("Robe");
        when(productRepository.save(product)).thenReturn(product);

        Product saved = productService.save(product);

        assertThat(saved).isSameAs(product);
        verify(productRepository).save(product);
    }

    @Test
    void delete_callsDeleteById() {
        productService.delete(5L);
        verify(productRepository).deleteById(5L);
    }
}
