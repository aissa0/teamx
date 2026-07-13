package com.boutique.vetements.controller.admin;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import com.boutique.maison.config.SecurityConfig;
import com.boutique.maison.controller.admin.AdminProductController;
import com.boutique.maison.model.Category;
import com.boutique.maison.model.Product;
import com.boutique.maison.model.ProductImage;
import com.boutique.maison.model.ProductVariant;
import com.boutique.maison.repository.ProductVariantRepository;
import com.boutique.maison.service.CategoryService;
import com.boutique.maison.service.ProductService;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(AdminProductController.class)
@Import(SecurityConfig.class)
class AdminProductControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private ProductService productService;

    @MockBean
    private CategoryService categoryService;

    @MockBean
    private ProductVariantRepository variantRepository;

    @MockBean
    private UserDetailsService userDetailsService;

    private Product buildProduct(Long id, String name) {
        Product p = new Product();
        p.setId(id);
        p.setName(name);
        p.setSlug(name.toLowerCase().replace(" ", "-"));
        p.setBasePrice(new BigDecimal("25000"));
        p.setImages(new ArrayList<>());
        p.setVariants(new ArrayList<>());
        return p;
    }

    // ── Security ─────────────────────────────────────────────────

    @Test
    void allAdminEndpoints_requireAuth() throws Exception {
        mockMvc.perform(get("/admin/produits"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrlPattern("**/connexion"));
    }

    @Test
    @WithMockUser(roles = "CLIENT")
    void allAdminEndpoints_forbidNonAdmin() throws Exception {
        mockMvc.perform(get("/admin/produits"))
                .andExpect(status().isForbidden());
    }

    // ── List ─────────────────────────────────────────────────────

    @Test
    @WithMockUser(roles = "ADMIN")
    void list_returnsProductsView() throws Exception {
        when(productService.findAll()).thenReturn(
                List.of(buildProduct(1L, "T-Shirt"), buildProduct(2L, "Robe")));
        when(categoryService.getAllCategories()).thenReturn(List.of());

        mockMvc.perform(get("/admin/produits"))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/products"))
                .andExpect(model().attributeExists("products"));
    }

    // ── Create Form ──────────────────────────────────────────────

    @Test
    @WithMockUser(roles = "ADMIN")
    void showCreateForm_returnsProductForm() throws Exception {
        when(categoryService.getAllCategories()).thenReturn(List.of());

        mockMvc.perform(get("/admin/produits/creer"))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/product-form"))
                .andExpect(model().attributeExists("product"))
                .andExpect(model().attributeExists("categories"))
                .andExpect(model().attribute("formAction", "/admin/produits/creer"));
    }

    // ── Create POST ──────────────────────────────────────────────

    @Test
    @WithMockUser(roles = "ADMIN")
    void createProduct_redirectsToList_onSuccess() throws Exception {
        Product saved = buildProduct(1L, "T-Shirt");
        when(productService.save(any(Product.class))).thenReturn(saved);
        when(categoryService.getAllCategories()).thenReturn(List.of());

        mockMvc.perform(post("/admin/produits/creer").with(csrf())
                        .param("name", "T-Shirt")
                        .param("description", "Un beau t-shirt")
                        .param("basePrice", "25000"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/produits"));

        verify(productService, atLeastOnce()).save(any(Product.class));
    }

    // ── Edit Form ────────────────────────────────────────────────

    @Test
    @WithMockUser(roles = "ADMIN")
    void showEditForm_returnsProductForm_whenProductExists() throws Exception {
        Product product = buildProduct(1L, "Robe");
        when(productService.findById(1L)).thenReturn(Optional.of(product));
        when(categoryService.getAllCategories()).thenReturn(List.of());

        mockMvc.perform(get("/admin/produits/modifier/1"))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/product-form"))
                .andExpect(model().attributeExists("product"));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void showEditForm_withVariants_rendersSeparateStockFormBeforeProductForm() throws Exception {
        Product product = buildProduct(1L, "Robe");
        ProductVariant variant = new ProductVariant();
        variant.setId(10L);
        variant.setSize("M");
        variant.setColor("Black");
        variant.setSku("SKU-1-0");
        variant.setStockQuantity(4);
        product.setVariants(List.of(variant));

        when(productService.findById(1L)).thenReturn(Optional.of(product));
        when(categoryService.getAllCategories()).thenReturn(List.of());

        MvcResult result = mockMvc.perform(get("/admin/produits/modifier/1"))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/product-form"))
                .andReturn();

        String html = result.getResponse().getContentAsString();
        assertTrue(html.indexOf("id=\"stockForm\"") >= 0);
        assertTrue(html.indexOf("id=\"stockForm\"") < html.indexOf("id=\"productForm\""));
        assertTrue(html.contains("form=\"stockForm\""));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void showEditForm_redirectsToList_whenProductNotFound() throws Exception {
        when(productService.findById(99L)).thenReturn(Optional.empty());

        mockMvc.perform(get("/admin/produits/modifier/99"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/produits"));
    }

    // ── Update POST ──────────────────────────────────────────────

    @Test
    @WithMockUser(roles = "ADMIN")
    void updateProduct_redirectsToList_onSuccess() throws Exception {
        Product existing = buildProduct(1L, "Robe");
        when(productService.findById(1L)).thenReturn(Optional.of(existing));
        when(categoryService.getAllCategories()).thenReturn(List.of());
        when(productService.save(any())).thenReturn(existing);

        mockMvc.perform(post("/admin/produits/modifier/1").with(csrf())
                        .param("name", "Robe Mise à Jour")
                        .param("description", "Description")
                        .param("basePrice", "30000"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/produits"));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void updateProduct_withImageUrl_updatesPrimaryImage() throws Exception {
        Product existing = buildProduct(1L, "Robe");
        ProductImage image = new ProductImage();
        image.setProduct(existing);
        image.setImageUrl("/old.jpg");
        image.setMainImage(true);
        existing.setImages(new ArrayList<>(List.of(image)));

        when(productService.findById(1L)).thenReturn(Optional.of(existing));
        when(categoryService.getAllCategories()).thenReturn(List.of());
        when(productService.save(any())).thenReturn(existing);

        mockMvc.perform(post("/admin/produits/modifier/1").with(csrf())
                        .param("name", "Robe Mise à Jour")
                        .param("description", "Description")
                        .param("basePrice", "30000")
                        .param("imageUrl", "https://example.com/new.jpg"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/produits"));

        verify(productService).save(argThat(p ->
                "https://example.com/new.jpg".equals(p.getPrimaryImage().getImageUrl())));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void updateProduct_withMultipartImage_updatesPrimaryImage() throws Exception {
        Product existing = buildProduct(1L, "Robe");
        ProductImage image = new ProductImage();
        image.setProduct(existing);
        image.setImageUrl("/old.jpg");
        image.setMainImage(true);
        existing.setImages(new ArrayList<>(List.of(image)));

        MockMultipartFile imageFile = new MockMultipartFile(
                "imageFile", "robe.png", "image/png", "fake image".getBytes());

        when(productService.findById(1L)).thenReturn(Optional.of(existing));
        when(categoryService.getAllCategories()).thenReturn(List.of());
        when(productService.save(any())).thenReturn(existing);

        mockMvc.perform(multipart("/admin/produits/modifier/1")
                        .file(imageFile)
                        .param("name", "Robe Mise à Jour")
                        .param("description", "Description")
                        .param("basePrice", "30000")
                        .param("imageUrl", "https://example.com/fallback.jpg")
                        .with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/produits"));

        verify(productService).save(argThat(p ->
                p.getPrimaryImage().getImageUrl().startsWith("/uploads/")
                        && p.getPrimaryImage().getImageUrl().endsWith(".png")));
    }

    // ── Stock Update ─────────────────────────────────────────────

    @Test
    @WithMockUser(roles = "ADMIN")
    void updateStock_redirectsToEditForm() throws Exception {
        ProductVariant variant = new ProductVariant();
        variant.setId(1L);
        when(variantRepository.findById(1L)).thenReturn(Optional.of(variant));
        when(variantRepository.save(any())).thenReturn(variant);

        mockMvc.perform(post("/admin/produits/stock/1").with(csrf())
                        .param("variantId", "1")
                        .param("newStock", "50"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/produits/modifier/1"));
    }

    // ── Toggle ───────────────────────────────────────────────────

    @Test
    @WithMockUser(roles = "ADMIN")
    void toggleActive_redirectsToList() throws Exception {
        Product product = buildProduct(1L, "T-Shirt");
        product.setActive(true);
        when(productService.findById(1L)).thenReturn(Optional.of(product));
        when(productService.save(any())).thenReturn(product);

        mockMvc.perform(post("/admin/produits/toggle/1").with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/produits"));

        verify(productService).save(argThat(p -> !p.isActive()));
    }

    // ── Delete ───────────────────────────────────────────────────

    @Test
    @WithMockUser(roles = "ADMIN")
    void delete_callsServiceAndRedirects() throws Exception {
        mockMvc.perform(post("/admin/produits/supprimer/1").with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/produits"));

        verify(productService).delete(1L);
    }

    // ── Category assignment on create ────────────────────────────

    @Test
    @WithMockUser(roles = "ADMIN")
    void createProduct_withCategory_assignsCategory() throws Exception {
        Category category = new Category();
        category.setId(2L);
        category.setName("Femmes");

        Product saved = buildProduct(5L, "Robe");
        when(categoryService.getAllCategories()).thenReturn(List.of(category));
        when(productService.save(any())).thenReturn(saved);

        mockMvc.perform(post("/admin/produits/creer").with(csrf())
                        .param("name", "Robe")
                        .param("description", "Belle robe")
                        .param("basePrice", "80000")
                        .param("categoryId", "2"))
                .andExpect(status().is3xxRedirection());

        verify(productService, atLeastOnce()).save(argThat(p -> p.getCategory() == category));
    }
}
