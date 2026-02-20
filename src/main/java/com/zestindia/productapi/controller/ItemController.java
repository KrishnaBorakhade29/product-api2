package com.zestindia.productapi.controller;

import com.zestindia.productapi.dto.request.ItemRequest;
import com.zestindia.productapi.dto.response.ApiResponse;
import com.zestindia.productapi.dto.response.ItemResponse;
import com.zestindia.productapi.service.ItemService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/products")
@RequiredArgsConstructor
@SecurityRequirement(name = "Bearer Authentication")
@Tag(name = "Items", description = "Manage items within products")
public class ItemController {

    private final ItemService itemService;

    @GetMapping("/{productId}/items")
    @Operation(summary = "Get all items for a product")
    public ResponseEntity<ApiResponse<List<ItemResponse>>> getItemsByProduct(@PathVariable Integer productId) {
        return ResponseEntity.ok(ApiResponse.success(
                itemService.getItemsByProductId(productId), "Items retrieved successfully"));
    }

    @PostMapping("/{productId}/items")
    @Operation(summary = "Add an item to a product")
    public ResponseEntity<ApiResponse<ItemResponse>> addItem(
            @PathVariable Integer productId,
            @Valid @RequestBody ItemRequest request) {
        return ResponseEntity.status(201).body(ApiResponse.success(
                itemService.addItemToProduct(productId, request), "Item added successfully"));
    }

    @PutMapping("/{productId}/items/{itemId}")
    @Operation(summary = "Update an item")
    public ResponseEntity<ApiResponse<ItemResponse>> updateItem(
            @PathVariable Integer productId,
            @PathVariable Integer itemId,
            @Valid @RequestBody ItemRequest request) {
        return ResponseEntity.ok(ApiResponse.success(
                itemService.updateItem(itemId, request), "Item updated successfully"));
    }

    @DeleteMapping("/{productId}/items/{itemId}")
    @Operation(summary = "Delete an item")
    public ResponseEntity<ApiResponse<Void>> deleteItem(
            @PathVariable Integer productId,
            @PathVariable Integer itemId) {
        itemService.deleteItem(itemId);
        return ResponseEntity.ok(ApiResponse.success(null, "Item deleted successfully"));
    }
}
