
package com.flashcart.flashcart.service;

import com.flashcart.flashcart.entity.OutboxEventType;
import com.flashcart.flashcart.entity.InventoryOutbox;
import com.flashcart.flashcart.entity.Product;
import com.flashcart.flashcart.exception.ProductDeletionException;
import com.flashcart.flashcart.exception.ResourceNotFoundException;
import com.flashcart.flashcart.repository.InventoryOutboxRepository;
import com.flashcart.flashcart.repository.ProductRepository;
import com.flashcart.flashcart.repository.PurchaseRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ProductService {

    private final ProductRepository productRepository;
    private final InventoryOutboxRepository outboxRepository;
    private final PurchaseRepository purchaseRepository;

    public ProductService(
            ProductRepository productRepository,
            InventoryOutboxRepository outboxRepository,
            PurchaseRepository purchaseRepository) {

        this.productRepository = productRepository;
        this.outboxRepository = outboxRepository;
        this.purchaseRepository = purchaseRepository;
    }

    // Add a new product
    @Transactional
    public Product saveProduct(Product product) {

        Product savedProduct = productRepository.save(product);

        // Save Redis synchronization event in the same transaction
        outboxRepository.save(
                new InventoryOutbox(savedProduct.getId())
        );

        return savedProduct;
    }

    // Get all products
    public List<Product> getAllProducts() {
        return productRepository.findAll();
    }

    // Get product by ID
    public Product getProductById(Long id) {
        return productRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Product not found with ID: " + id
                        ));
    }

    // Update product
    @Transactional
    public Product updateProduct(Long id, Product updatedProduct) {

        Product existingProduct = getProductById(id);

        existingProduct.setName(updatedProduct.getName());
        existingProduct.setDescription(updatedProduct.getDescription());
        existingProduct.setPrice(updatedProduct.getPrice());
        existingProduct.setStock(updatedProduct.getStock());

        Product savedProduct = productRepository.save(existingProduct);

        // Save Redis synchronization event
        outboxRepository.save(
                new InventoryOutbox(savedProduct.getId())
        );

        return savedProduct;
    }

    // Delete product
    @Transactional
    public void deleteProduct(Long id) {

        Product product = getProductById(id);

        // Preserve products that have purchase history
        if (purchaseRepository.existsByProduct_Id(id)) {
            throw new ProductDeletionException(
                    "Product cannot be deleted because purchase history exists"
            );
        }

        // Schedule Redis key cleanup
        outboxRepository.save(
                new InventoryOutbox(id, OutboxEventType.DELETE)
        );

        productRepository.delete(product);
    }
}
