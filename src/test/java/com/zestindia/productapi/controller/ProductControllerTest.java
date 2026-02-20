package com.zestindia.productapi.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.zestindia.productapi.dto.request.LoginRequest;
import com.zestindia.productapi.dto.request.ProductRequest;
import com.zestindia.productapi.dto.request.RegisterRequest;
import com.zestindia.productapi.repository.ProductRepository;
import com.zestindia.productapi.repository.RefreshTokenRepository;
import com.zestindia.productapi.repository.UserRepository;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
@DisplayName("ProductController Integration Tests")
class ProductControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private RefreshTokenRepository refreshTokenRepository;

    private static String accessToken;
    private static Integer createdProductId;

    @BeforeEach
    void cleanupIfNeeded() {
        // Only cleanup on first test
    }

    private String getAuthToken() throws Exception {
        // Register user
        RegisterRequest register = new RegisterRequest();
        register.setUsername("testuser_ctrl");
        register.setPassword("password123");
        register.setRole("ROLE_ADMIN");

        try {
            mockMvc.perform(post("/api/v1/auth/register")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(register)));
        } catch (Exception ignored) {}

        // Login
        LoginRequest login = new LoginRequest();
        login.setUsername("testuser_ctrl");
        login.setPassword("password123");

        MvcResult result = mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(login)))
                .andExpect(status().isOk())
                .andReturn();

        String response = result.getResponse().getContentAsString();
        return objectMapper.readTree(response).get("data").get("accessToken").asText();
    }

    @Test
    @Order(1)
    @DisplayName("Should reject unauthenticated request")
    void getProducts_WithoutToken_ShouldReturn401() throws Exception {
        mockMvc.perform(get("/api/v1/products"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @Order(2)
    @DisplayName("Should get all products with valid token")
    void getProducts_WithToken_ShouldReturn200() throws Exception {
        String token = getAuthToken();

        mockMvc.perform(get("/api/v1/products")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data").exists());
    }

    @Test
    @Order(3)
    @DisplayName("Should create a product")
    void createProduct_WithValidData_ShouldReturn201() throws Exception {
        String token = getAuthToken();

        ProductRequest request = new ProductRequest();
        request.setProductName("Integration Test Product");

        MvcResult result = mockMvc.perform(post("/api/v1/products")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.productName").value("Integration Test Product"))
                .andReturn();

        String response = result.getResponse().getContentAsString();
        createdProductId = objectMapper.readTree(response).get("data").get("id").asInt();
    }

    @Test
    @Order(4)
    @DisplayName("Should fail validation on blank product name")
    void createProduct_WithBlankName_ShouldReturn400() throws Exception {
        String token = getAuthToken();

        ProductRequest request = new ProductRequest();
        request.setProductName("");

        mockMvc.perform(post("/api/v1/products")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false));
    }

    @Test
    @Order(5)
    @DisplayName("Should return 404 for non-existent product")
    void getProduct_WithInvalidId_ShouldReturn404() throws Exception {
        String token = getAuthToken();

        mockMvc.perform(get("/api/v1/products/99999")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.success").value(false));
    }
}
