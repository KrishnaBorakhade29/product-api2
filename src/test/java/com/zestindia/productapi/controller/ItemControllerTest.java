package com.zestindia.productapi.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.zestindia.productapi.dto.request.ItemRequest;
import com.zestindia.productapi.dto.request.LoginRequest;
import com.zestindia.productapi.dto.request.ProductRequest;
import com.zestindia.productapi.dto.request.RegisterRequest;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
@DisplayName("ItemController Integration Tests")
class ItemControllerTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private ObjectMapper objectMapper;

    private static Integer productId;

    private String getAuthToken() throws Exception {
        RegisterRequest register = new RegisterRequest();
        register.setUsername("itemtest_user");
        register.setPassword("password123");
        register.setRole("ROLE_USER");
        try {
            mockMvc.perform(post("/api/v1/auth/register")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(register)));
        } catch (Exception ignored) {}

        LoginRequest login = new LoginRequest();
        login.setUsername("itemtest_user");
        login.setPassword("password123");

        MvcResult result = mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(login)))
                .andExpect(status().isOk())
                .andReturn();

        return objectMapper.readTree(result.getResponse().getContentAsString())
                .get("data").get("accessToken").asText();
    }

    private Integer createProduct(String token) throws Exception {
        ProductRequest req = new ProductRequest();
        req.setProductName("Item Test Product");

        MvcResult result = mockMvc.perform(post("/api/v1/products")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isCreated())
                .andReturn();

        return objectMapper.readTree(result.getResponse().getContentAsString())
                .get("data").get("id").asInt();
    }

    @Test
    @Order(1)
    @DisplayName("Should add item to product")
    void addItem_WithValidData_ShouldReturn201() throws Exception {
        String token = getAuthToken();
        productId = createProduct(token);

        ItemRequest req = new ItemRequest();
        req.setQuantity(5);

        mockMvc.perform(post("/api/v1/products/" + productId + "/items")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.quantity").value(5))
                .andExpect(jsonPath("$.data.productId").value(productId));
    }

    @Test
    @Order(2)
    @DisplayName("Should get all items for a product")
    void getItems_ShouldReturnList() throws Exception {
        String token = getAuthToken();
        if (productId == null) productId = createProduct(token);

        mockMvc.perform(get("/api/v1/products/" + productId + "/items")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data").isArray());
    }

    @Test
    @Order(3)
    @DisplayName("Should reject item with quantity zero")
    void addItem_WithZeroQuantity_ShouldReturn400() throws Exception {
        String token = getAuthToken();
        if (productId == null) productId = createProduct(token);

        ItemRequest req = new ItemRequest();
        req.setQuantity(0);

        mockMvc.perform(post("/api/v1/products/" + productId + "/items")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false));
    }

    @Test
    @Order(4)
    @DisplayName("Should return 404 for items on non-existent product")
    void getItems_ForNonExistentProduct_ShouldReturn404() throws Exception {
        String token = getAuthToken();

        mockMvc.perform(get("/api/v1/products/99999/items")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.success").value(false));
    }
}
