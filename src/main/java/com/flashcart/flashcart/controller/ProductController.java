
package com.flashcart.flashcart.controller;

import jakarta.validation.Valid;

import com.flashcart.flashcart.dto.PurchaseResponse;
import com.flashcart.flashcart.entity.Product;
import com.flashcart.flashcart.service.ProductService;
import com.flashcart.flashcart.service.PurchaseService;

import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/products")
public class ProductController {

    private final ProductService productService;
    private final PurchaseService purchaseService;

    public ProductController(
            ProductService productService,
            PurchaseService purchaseService
    ) {
        this.productService = productService;
        this.purchaseService = purchaseService;
    }

    // Add a new product
    @PostMapping
    public Product createProduct(@Valid @RequestBody Product product) {
        return productService.saveProduct(product);
    }

    // Get all products
    @GetMapping
    public List<Product> getAllProducts() {
        return productService.getAllProducts();
    }

    // Get product by ID
    @GetMapping("/{id}")
    public Product getProductById(@PathVariable Long id) {
        return productService.getProductById(id);
    }

    // Update product
    @PutMapping("/{id}")
    public Product updateProduct(
            @PathVariable Long id,
            @Valid @RequestBody Product product
    ) {
        return productService.updateProduct(id, product);
    }

    // Purchase product
    @PostMapping("/{id}/purchase")
    public PurchaseResponse purchaseProduct(
            @PathVariable Long id,
            @RequestHeader("Idempotency-Key") String idempotencyKey,
            Authentication authentication
    ) {

        String userEmail = authentication.getName();

        return purchaseService.purchaseProduct(
                id,
                userEmail,
                idempotencyKey
        );
    }

    // Delete product
    @DeleteMapping("/{id}")
    public void deleteProduct(@PathVariable Long id) {
        productService.deleteProduct(id);
    }
}
