package com.boutique.vetements.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.test.web.servlet.MockMvc;

import com.boutique.maison.config.SecurityConfig;
import com.boutique.maison.controller.ProductController;
import com.boutique.maison.model.Product;
import com.boutique.maison.service.CategoryService;
import com.boutique.maison.service.ProductService;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(ProductController.class)
@Import(SecurityConfig.class)
class ProductControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private ProductService productService;

    @MockBean
    private CategoryService categoryService;

    @MockBean
    private UserDetailsService userDetailsService;

    // ── /catalogue ─────────────────────────────────────────────

    @Test
    void catalogue_returnsView_withProductsAndCategories() throws Exception {
        when(productService.findWithFilters(any(), any(), any(), any())).thenReturn(List.of());
        when(categoryService.getAllCategories()).thenReturn(List.of());

        mockMvc.perform(get("/catalogue"))
                .andExpect(status().isOk())
                .andExpect(view().name("catalogue"))
                .andExpect(model().attributeExists("products"))
                .andExpect(model().attributeExists("categories"));
    }

    @Test
    void catalogue_withSearchParam_passesSearchToService() throws Exception {
        when(productService.findWithFilters(isNull(), isNull(), isNull(), eq("chemise")))
                .thenReturn(List.of(new Product()));
        when(categoryService.getAllCategories()).thenReturn(List.of());

        mockMvc.perform(get("/catalogue").param("recherche", "chemise"))
                .andExpect(status().isOk())
                .andExpect(model().attributeExists("products"));
    }

    @Test
    void catalogue_withCategoryParam_setsSelectedCategory() throws Exception {
        when(productService.findWithFilters(eq(1L), any(), any(), any())).thenReturn(List.of());
        when(categoryService.getAllCategories()).thenReturn(List.of());

        mockMvc.perform(get("/catalogue").param("categorie", "1"))
                .andExpect(status().isOk())
                .andExpect(model().attribute("selectedCategory", 1L));
    }

    @Test
    void catalogue_withPriceRange_setsPriceAttributes() throws Exception {
        when(productService.findWithFilters(any(), eq(new BigDecimal("1000")),
                eq(new BigDecimal("50000")), any())).thenReturn(List.of());
        when(categoryService.getAllCategories()).thenReturn(List.of());

        mockMvc.perform(get("/catalogue")
                        .param("prixMin", "1000")
                        .param("prixMax", "50000"))
                .andExpect(status().isOk())
                .andExpect(model().attribute("prixMin", new BigDecimal("1000")))
                .andExpect(model().attribute("prixMax", new BigDecimal("50000")));
    }

    // ── /produit/{slug} ─────────────────────────────────────────

    @Test
    void productDetail_returnsProductView_whenFound() throws Exception {
        Product product = new Product();
        product.setName("Chemise Blanche");
        product.setSlug("chemise-blanche");
        when(productService.findBySlug("chemise-blanche")).thenReturn(Optional.of(product));

        mockMvc.perform(get("/produit/chemise-blanche"))
                .andExpect(status().isOk())
                .andExpect(view().name("product"))
                .andExpect(model().attributeExists("product"));
    }

    @Test
    void productDetail_redirectsToCatalogue_whenNotFound() throws Exception {
        when(productService.findBySlug("unknown-slug")).thenReturn(Optional.empty());

        mockMvc.perform(get("/produit/unknown-slug"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/catalogue"));
    }

    @Test
    void catalogue_isPubliclyAccessible() throws Exception {
        when(productService.findWithFilters(any(), any(), any(), any())).thenReturn(List.of());
        when(categoryService.getAllCategories()).thenReturn(List.of());

        mockMvc.perform(get("/catalogue"))
                .andExpect(status().isOk());
    }
}
