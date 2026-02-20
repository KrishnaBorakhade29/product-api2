package com.zestindia.productapi.service;

import com.zestindia.productapi.dto.request.ProductRequest;
import com.zestindia.productapi.dto.response.ProductResponse;
import com.zestindia.productapi.entity.Product;
import com.zestindia.productapi.exception.ResourceNotFoundException;
import com.zestindia.productapi.repository.ProductRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("ProductService Unit Tests")
class ProductServiceTest {

    @Mock
    private ProductRepository productRepository;

    @InjectMocks
    private ProductService productService;

    private Product product;

    @BeforeEach
    void setUp() {
        product = Product.builder()
                .id(1)
                .productName("Test Product")
                .createdBy("testuser")
                .createdOn(LocalDateTime.now())
                .build();
    }

    @Test
    @DisplayName("Should return paginated products")
    void getAllProducts_ShouldReturnPagedResults() {
        Page<Product> page = new PageImpl<>(List.of(product));
        when(productRepository.findAll(any(Pageable.class))).thenReturn(page);

        Page<ProductResponse> result = productService.getAllProducts(0, 10);

        assertThat(result.getContent()).hasSize(1);
        assertThat(result.getContent().get(0).getProductName()).isEqualTo("Test Product");
        verify(productRepository).findAll(any(Pageable.class));
    }

    @Test
    @DisplayName("Should return product by ID")
    void getById_WhenProductExists_ShouldReturnProduct() {
        when(productRepository.findById(1)).thenReturn(Optional.of(product));

        ProductResponse result = productService.getById(1);

        assertThat(result.getId()).isEqualTo(1);
        assertThat(result.getProductName()).isEqualTo("Test Product");
        assertThat(result.getCreatedBy()).isEqualTo("testuser");
    }

    @Test
    @DisplayName("Should throw exception when product not found")
    void getById_WhenProductNotFound_ShouldThrowException() {
        when(productRepository.findById(99)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> productService.getById(99))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Product not found with id: 99");
    }

    @Test
    @DisplayName("Should create product successfully")
    void create_ShouldSaveAndReturnProduct() {
        ProductRequest request = new ProductRequest();
        request.setProductName("New Product");

        when(productRepository.save(any(Product.class))).thenReturn(product);

        ProductResponse result = productService.create(request, "admin");

        assertThat(result).isNotNull();
        assertThat(result.getProductName()).isEqualTo("Test Product");
        verify(productRepository).save(any(Product.class));
    }

    @Test
    @DisplayName("Should update product successfully")
    void update_WhenProductExists_ShouldUpdateAndReturn() {
        ProductRequest request = new ProductRequest();
        request.setProductName("Updated Product");

        Product updatedProduct = Product.builder()
                .id(1).productName("Updated Product")
                .createdBy("testuser").createdOn(LocalDateTime.now())
                .modifiedBy("admin").modifiedOn(LocalDateTime.now())
                .build();

        when(productRepository.findById(1)).thenReturn(Optional.of(product));
        when(productRepository.save(any(Product.class))).thenReturn(updatedProduct);

        ProductResponse result = productService.update(1, request, "admin");

        assertThat(result.getProductName()).isEqualTo("Updated Product");
        assertThat(result.getModifiedBy()).isEqualTo("admin");
    }

    @Test
    @DisplayName("Should delete product successfully")
    void delete_WhenProductExists_ShouldDelete() {
        when(productRepository.findById(1)).thenReturn(Optional.of(product));

        assertThatCode(() -> productService.delete(1)).doesNotThrowAnyException();
        verify(productRepository).delete(product);
    }

    @Test
    @DisplayName("Should throw exception on delete when product not found")
    void delete_WhenProductNotFound_ShouldThrowException() {
        when(productRepository.findById(99)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> productService.delete(99))
                .isInstanceOf(ResourceNotFoundException.class);
    }
}
