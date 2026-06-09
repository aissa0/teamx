package com.boutique.maison;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Full-stack integration tests: loads the complete Spring context including
 * the real H2 database and data.sql seed data.
 */
@SpringBootTest
@AutoConfigureMockMvc
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_CLASS)
class WebIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    // ── Public pages ─────────────────────────────────────────────

    @Test
    void homePage_isOk() throws Exception {
        mockMvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(view().name("index"))
                .andExpect(model().attributeExists("products"))
                .andExpect(model().attributeExists("categories"));
    }

    @Test
    void loginPage_isOk() throws Exception {
        mockMvc.perform(get("/connexion"))
                .andExpect(status().isOk())
                .andExpect(view().name("login"));
    }

    @Test
    void registerPage_isOk() throws Exception {
        mockMvc.perform(get("/inscription"))
                .andExpect(status().isOk())
                .andExpect(view().name("register"));
    }

    @Test
    void cataloguePage_isOk_withNoFilters() throws Exception {
        mockMvc.perform(get("/catalogue"))
                .andExpect(status().isOk())
                .andExpect(view().name("catalogue"))
                .andExpect(model().attributeExists("products"))
                .andExpect(model().attributeExists("categories"));
    }

    @Test
    void cataloguePage_isOk_withCategoryFilter() throws Exception {
        mockMvc.perform(get("/catalogue").param("categorie", "1"))
                .andExpect(status().isOk())
                .andExpect(view().name("catalogue"))
                .andExpect(model().attributeExists("products"));
    }

    @Test
    void cataloguePage_isOk_withSearchFilter() throws Exception {
        mockMvc.perform(get("/catalogue").param("recherche", "Chemise"))
                .andExpect(status().isOk())
                .andExpect(view().name("catalogue"));
    }

    @Test
    void cataloguePage_isOk_withPriceRange() throws Exception {
        mockMvc.perform(get("/catalogue")
                        .param("prixMin", "1000")
                        .param("prixMax", "500000"))
                .andExpect(status().isOk())
                .andExpect(view().name("catalogue"));
    }

    @Test
    void cartPage_isOk_anonymously() throws Exception {
        mockMvc.perform(get("/panier"))
                .andExpect(status().isOk())
                .andExpect(view().name("cart"));
    }

    @Test
    void unknownProductSlug_redirectsToCatalogue() throws Exception {
        mockMvc.perform(get("/produit/does-not-exist"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/catalogue"));
    }

    // ── Security: Admin access ───────────────────────────────────

    @Test
    void adminPage_redirectsToLogin_whenUnauthenticated() throws Exception {
        mockMvc.perform(get("/admin"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrlPattern("**/connexion"));
    }

    @Test
    @WithMockUser(roles = "CLIENT")
    void adminPage_isForbidden_forClientRole() throws Exception {
        mockMvc.perform(get("/admin"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void adminDashboard_isOk_forAdmin() throws Exception {
        mockMvc.perform(get("/admin"))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/dashboard"));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void adminProducts_isOk_forAdmin() throws Exception {
        mockMvc.perform(get("/admin/produits"))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/products"))
                .andExpect(model().attributeExists("products"));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void adminCreateForm_isOk_forAdmin() throws Exception {
        mockMvc.perform(get("/admin/produits/creer"))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/product-form"));
    }

    // ── Registration flow ────────────────────────────────────────

    @Test
    void register_redirectsToLogin_onSuccess() throws Exception {
        mockMvc.perform(post("/inscription").with(csrf())
                        .param("email", "newuser@integration.test")
                        .param("password", "password123")
                        .param("prenom", "Integration")
                        .param("nom", "Test"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/connexion?registered=true"));
    }

    @Test
    void register_staysOnForm_whenEmailAlreadyTaken() throws Exception {
        // Register once
        mockMvc.perform(post("/inscription").with(csrf())
                .param("email", "duplicate@integration.test")
                .param("password", "pw")
                .param("prenom", "A")
                .param("nom", "B"));

        // Try again with same email
        mockMvc.perform(post("/inscription").with(csrf())
                        .param("email", "duplicate@integration.test")
                        .param("password", "pw2")
                        .param("prenom", "C")
                        .param("nom", "D"))
                .andExpect(status().isOk())
                .andExpect(view().name("register"))
                .andExpect(model().attributeExists("erreur"));
    }
}
