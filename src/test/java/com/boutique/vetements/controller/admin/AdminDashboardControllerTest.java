package com.boutique.vetements.controller.admin;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import com.boutique.maison.config.SecurityConfig;
import com.boutique.maison.controller.admin.AdminDashboardController;
import com.boutique.maison.repository.OrderRepository;
import com.boutique.maison.repository.ProductRepository;
import com.boutique.maison.repository.UserRepository;

import java.util.List;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(AdminDashboardController.class)
@Import(SecurityConfig.class)
class AdminDashboardControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private ProductRepository productRepository;

    @MockBean
    private UserRepository userRepository;

    @MockBean
    private OrderRepository orderRepository;

    @MockBean
    private UserDetailsService userDetailsService;

    @Test
    void dashboard_redirectsToLogin_whenUnauthenticated() throws Exception {
        mockMvc.perform(get("/admin"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrlPattern("**/connexion"));
    }

    @Test
    @WithMockUser(roles = "CLIENT")
    void dashboard_returns403_whenNotAdmin() throws Exception {
        mockMvc.perform(get("/admin"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void dashboard_returnsDashboardView_whenAdmin() throws Exception {
        when(productRepository.count()).thenReturn(10L);
        when(userRepository.count()).thenReturn(5L);
        when(orderRepository.count()).thenReturn(3L);
        when(orderRepository.findAll()).thenReturn(List.of());

        mockMvc.perform(get("/admin"))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/dashboard"))
                .andExpect(model().attribute("totalProducts", 10L))
                .andExpect(model().attribute("totalUsers", 5L))
                .andExpect(model().attribute("totalOrders", 3L))
                .andExpect(model().attributeExists("recentOrders"));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void dashboard_trailingSlash_alsoWorks() throws Exception {
        when(productRepository.count()).thenReturn(0L);
        when(userRepository.count()).thenReturn(0L);
        when(orderRepository.count()).thenReturn(0L);
        when(orderRepository.findAll()).thenReturn(List.of());

        mockMvc.perform(get("/admin/"))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/dashboard"));
    }
}
