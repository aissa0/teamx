package com.boutique.vetements.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import com.boutique.maison.config.SecurityConfig;
import com.boutique.maison.controller.HomeController;
import com.boutique.maison.model.Category;
import com.boutique.maison.model.Product;
import com.boutique.maison.service.CategoryService;
import com.boutique.maison.service.ProductService;

import java.util.List;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(HomeController.class)
@Import(SecurityConfig.class)
class HomeControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private ProductService productService;

    @MockBean
    private CategoryService categoryService;

    @MockBean
    private UserDetailsService userDetailsService;

    @Test
    void homePage_returnsIndexView_withProductsAndCategories() throws Exception {
        Product p1 = new Product();
        p1.setName("Chemise");
        Category c1 = new Category();
        c1.setName("Hommes");

        when(productService.getLatestProducts()).thenReturn(List.of(p1));
        when(categoryService.getRootCategories()).thenReturn(List.of(c1));

        mockMvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(view().name("index"))
                .andExpect(model().attributeExists("products"))
                .andExpect(model().attributeExists("categories"));
    }

    @Test
    void homePage_isAccessibleWithoutAuthentication() throws Exception {
        when(productService.getLatestProducts()).thenReturn(List.of());
        when(categoryService.getRootCategories()).thenReturn(List.of());

        mockMvc.perform(get("/"))
                .andExpect(status().isOk());
    }

    @Test
    @WithMockUser
    void homePage_isAccessibleWithAuthentication() throws Exception {
        when(productService.getLatestProducts()).thenReturn(List.of());
        when(categoryService.getRootCategories()).thenReturn(List.of());

        mockMvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(view().name("index"));
    }

    @Test
    void homePage_returnsEmptyLists_whenNoData() throws Exception {
        when(productService.getLatestProducts()).thenReturn(List.of());
        when(categoryService.getRootCategories()).thenReturn(List.of());

        mockMvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(model().attribute("products", List.of()))
                .andExpect(model().attribute("categories", List.of()));
    }
}
