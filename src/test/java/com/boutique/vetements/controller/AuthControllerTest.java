package com.boutique.vetements.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.test.web.servlet.MockMvc;

import com.boutique.maison.config.SecurityConfig;
import com.boutique.maison.controller.AuthController;
import com.boutique.maison.model.User;
import com.boutique.maison.service.UserService;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(AuthController.class)
@Import(SecurityConfig.class)
class AuthControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private UserService userService;

    @MockBean
    private UserDetailsService userDetailsService;

    // ── GET /connexion ──────────────────────────────────────────

    @Test
    void loginPage_returnsLoginView() throws Exception {
        mockMvc.perform(get("/connexion"))
                .andExpect(status().isOk())
                .andExpect(view().name("login"));
    }

    @Test
    void loginPage_withErreurParam_addsErrorAttribute() throws Exception {
        mockMvc.perform(get("/connexion").param("erreur", "true"))
                .andExpect(status().isOk())
                .andExpect(model().attributeExists("erreur"));
    }

    @Test
    void loginPage_withRegisteredParam_addsSuccessAttribute() throws Exception {
        mockMvc.perform(get("/connexion").param("registered", "true"))
                .andExpect(status().isOk())
                .andExpect(model().attributeExists("success"));
    }

    // ── GET /inscription ────────────────────────────────────────

    @Test
    void registerPage_returnsRegisterView() throws Exception {
        mockMvc.perform(get("/inscription"))
                .andExpect(status().isOk())
                .andExpect(view().name("register"));
    }

    // ── POST /inscription ───────────────────────────────────────

    @Test
    void register_redirectsToLogin_onSuccess() throws Exception {
        User user = new User();
        user.setEmail("new@test.com");
        when(userService.register(anyString(), anyString(), anyString(), anyString()))
                .thenReturn(user);

        mockMvc.perform(post("/inscription").with(csrf())
                        .param("email", "new@test.com")
                        .param("password", "secret123")
                        .param("prenom", "Jean")
                        .param("nom", "Dupont"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/connexion?registered=true"));
    }

    @Test
    void register_returnsRegisterView_onDuplicateEmail() throws Exception {
        when(userService.register(anyString(), anyString(), anyString(), anyString()))
                .thenThrow(new RuntimeException("Cet email est déjà utilisé."));

        mockMvc.perform(post("/inscription").with(csrf())
                        .param("email", "taken@test.com")
                        .param("password", "pw")
                        .param("prenom", "A")
                        .param("nom", "B"))
                .andExpect(status().isOk())
                .andExpect(view().name("register"))
                .andExpect(model().attributeExists("erreur"));
    }

    @Test
    void loginAndRegisterPages_arePubliclyAccessible() throws Exception {
        mockMvc.perform(get("/connexion")).andExpect(status().isOk());
        mockMvc.perform(get("/inscription")).andExpect(status().isOk());
    }
}
