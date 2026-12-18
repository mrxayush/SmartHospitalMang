package com.hcl.smarthospitalmanagment.controller;

import com.hcl.smarthospitalmanagment.Enum.Role;
import com.hcl.smarthospitalmanagment.config.SecurityConfig;
import com.hcl.smarthospitalmanagment.dto.UserResponse;
import com.hcl.smarthospitalmanagment.service.AuthService;
import com.hcl.smarthospitalmanagment.service.CustomUserDetailsService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.security.servlet.UserDetailsServiceAutoConfiguration;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.containsString;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(controllers = AuthController.class, excludeAutoConfiguration = UserDetailsServiceAutoConfiguration.class)
@Import(SecurityConfig.class)
class AuthControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @MockitoBean
    private AuthService authService;

    @MockitoBean
    private CustomUserDetailsService customUserDetailsService;

    @Test
    void loginPageRenders() throws Exception {
        mockMvc.perform(get("/login"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Sign In")))
                .andExpect(content().string(containsString("Register here")));
    }

    @Test
    void registerPageRendersPatientFormOnly() throws Exception {
        mockMvc.perform(get("/register"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Register as Patient")));
    }

    @Test
    void registerPatientSuccessRedirectsToLogin() throws Exception {
        UserResponse response = new UserResponse();
        response.setId(1L);
        response.setUsername("rahul");
        response.setFullName("Rahul Verma");
        response.setEmail("rahul@example.com");
        response.setRole(Role.PATIENT);

        when(authService.registerUser(any())).thenReturn(response);

        mockMvc.perform(post("/register")
                        .with(csrf())
                        .param("fullName", "Rahul Verma")
                        .param("username", "rahul")
                        .param("email", "rahul@example.com")
                        .param("phoneNo", "9876543210")
                        .param("gender", "Male")
                        .param("patientAge", "22")
                        .param("password", "secret123")
                        .param("confirmPassword", "secret123"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login"))
                .andExpect(flash().attributeExists("success"));
    }

    @Test
    void registerUserErrorRedirectsBackWithError() throws Exception {
        when(authService.registerUser(any())).thenThrow(new RuntimeException("Username is already taken."));

        mockMvc.perform(post("/register")
                        .with(csrf())
                        .param("fullName", "Rahul Verma")
                        .param("username", "rahul")
                        .param("email", "rahul@example.com")
                        .param("password", "secret123")
                        .param("confirmPassword", "secret123"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/register"))
                .andExpect(flash().attribute("error", "Username is already taken."));
    }

    @Test
    @WithMockUser(username = "rahul", roles = "PATIENT")
    void accessDeniedPageRendersForAuthenticatedUser() throws Exception {
        mockMvc.perform(get("/access-denied"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Access Denied")));
    }

    @Test
    void loginRedirectsByRole() throws Exception {
        when(customUserDetailsService.loadUserByUsername("patient1")).thenReturn(
                User.withUsername("patient1").password(passwordEncoder.encode("secret123")).roles("PATIENT").build());
        when(customUserDetailsService.loadUserByUsername("doctor1")).thenReturn(
                User.withUsername("doctor1").password(passwordEncoder.encode("secret123")).roles("DOCTOR").build());
        when(customUserDetailsService.loadUserByUsername("admin")).thenReturn(
                User.withUsername("admin").password(passwordEncoder.encode("admin123")).roles("ADMIN").build());

        mockMvc.perform(post("/login").with(csrf()).param("username", "patient1").param("password", "secret123"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/appointments"));

        mockMvc.perform(post("/login").with(csrf()).param("username", "doctor1").param("password", "secret123"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/doctor"));

        mockMvc.perform(post("/login").with(csrf()).param("username", "admin").param("password", "admin123"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/"));
    }

    @Test
    void unauthenticatedApiRequestReturns401() throws Exception {
        mockMvc.perform(get("/api/doctors"))
                .andExpect(status().isUnauthorized());
    }
}
