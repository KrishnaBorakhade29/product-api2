package com.zestindia.productapi.service;

import com.zestindia.productapi.dto.request.ItemRequest;
import com.zestindia.productapi.dto.response.ItemResponse;
import com.zestindia.productapi.entity.Item;
import com.zestindia.productapi.entity.Product;
import com.zestindia.productapi.exception.ResourceNotFoundException;
import com.zestindia.productapi.repository.ItemRepository;
import com.zestindia.productapi.repository.ProductRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("ItemService Unit Tests")
class ItemServiceTest {

    @Mock
    private ItemRepository itemRepository;

    @Mock
    private ProductRepository productRepository;

    @InjectMocks
    private ItemService itemService;

    private Product product;
    private Item item;

    @BeforeEach
    void setUp() {
        product = Product.builder()
                .id(1).productName("Test Product")
                .createdBy("admin").createdOn(LocalDateTime.now())
                .build();

        item = Item.builder().id(1).quantity(10).product(product).build();
    }

    @Test
    @DisplayName("Should return items for a valid product")
    void getItemsByProductId_WhenProductExists_ShouldReturnItems() {
        when(productRepository.existsById(1)).thenReturn(true);
        when(itemRepository.findByProductId(1)).thenReturn(List.of(item));

        List<ItemResponse> result = itemService.getItemsByProductId(1);

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getQuantity()).isEqualTo(10);
        assertThat(result.get(0).getProductId()).isEqualTo(1);
    }

    @Test
    @DisplayName("Should throw exception when product not found for items")
    void getItemsByProductId_WhenProductNotFound_ShouldThrow() {
        when(productRepository.existsById(99)).thenReturn(false);

        assertThatThrownBy(() -> itemService.getItemsByProductId(99))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Product not found with id: 99");
    }

    @Test
    @DisplayName("Should add item to product successfully")
    void addItemToProduct_ShouldSaveAndReturn() {
        ItemRequest request = new ItemRequest();
        request.setQuantity(5);

        when(productRepository.findById(1)).thenReturn(Optional.of(product));
        when(itemRepository.save(any(Item.class))).thenReturn(item);

        ItemResponse result = itemService.addItemToProduct(1, request);

        assertThat(result).isNotNull();
        assertThat(result.getQuantity()).isEqualTo(10);
        verify(itemRepository).save(any(Item.class));
    }
}
