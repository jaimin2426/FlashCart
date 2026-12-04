
package com.flashcart.flashcart.service;

import com.flashcart.flashcart.exception.IdempotencyConflictException;
import com.flashcart.flashcart.exception.OutOfStockException;
import jakarta.persistence.EntityManager;
import com.flashcart.flashcart.dto.PurchaseResponse;
import com.flashcart.flashcart.entity.*;
import com.flashcart.flashcart.repository.*;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Service
public class PurchaseService {

    private final EntityManager entityManager;
    private final PurchaseRepository purchaseRepository;
    private final ProductRepository productRepository;
    private final UserRepository userRepository;
    private final InventoryOutboxRepository outboxRepository;

    public PurchaseService(
            PurchaseRepository purchaseRepository,
            ProductRepository productRepository,
            UserRepository userRepository,
            InventoryOutboxRepository outboxRepository,
            EntityManager entityManager
    ) {
        this.purchaseRepository = purchaseRepository;
        this.productRepository = productRepository;
        this.userRepository = userRepository;
        this.outboxRepository = outboxRepository;
        this.entityManager = entityManager;
    }

    @Transactional
    public PurchaseResponse purchaseProduct(
            Long productId,
            String userEmail,
            String idempotencyKey
    ) {

        if (idempotencyKey == null ||
                idempotencyKey.isBlank() ||
                idempotencyKey.length() > 100) {
            throw new IllegalArgumentException(
                    "A valid Idempotency-Key header is required"
            );
        }

        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() ->
                        new IllegalArgumentException("User not found"));

        String lockKey = user.getId() + ":" + idempotencyKey;

        entityManager.createNativeQuery(
                        "SELECT pg_advisory_xact_lock(hashtextextended(CAST(:lockKey AS text), 0))"
                )
                .setParameter("lockKey", lockKey)
                .getSingleResult();

        var existingPurchase =
                purchaseRepository.findByUserIdAndIdempotencyKey(
                        user.getId(),
                        idempotencyKey
                );

        if (existingPurchase.isPresent()) {

            Purchase existing = existingPurchase.get();

            if (!existing.getProduct().getId().equals(productId)) {
                throw new IdempotencyConflictException(
                        "Idempotency-Key already used for a different product"
                );
            }

            return toResponse(existing);
        }

        Product product = productRepository.findById(productId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Product not found"));

        int updatedRows =
                productRepository.decreaseStockIfAvailable(productId);

        if (updatedRows == 0) {
            throw new OutOfStockException("Product is out of stock");
        }

        BigDecimal unitPrice = product.getPrice();
        BigDecimal totalPrice = unitPrice;

        Purchase purchase = new Purchase();
        purchase.setUser(user);
        purchase.setProduct(product);
        purchase.setQuantity(1);
        purchase.setUnitPrice(unitPrice);
        purchase.setTotalPrice(totalPrice);
        purchase.setIdempotencyKey(idempotencyKey);
        purchase.setStatus(PurchaseStatus.CONFIRMED);

        Purchase savedPurchase = purchaseRepository.save(purchase);

        InventoryOutbox outbox = new InventoryOutbox(productId);
        outboxRepository.save(outbox);

        return toResponse(savedPurchase);
    }

    private PurchaseResponse toResponse(Purchase purchase) {

        return new PurchaseResponse(
                purchase.getId(),
                purchase.getProduct().getId(),
                purchase.getProduct().getName(),
                purchase.getQuantity(),
                purchase.getUnitPrice(),
                purchase.getTotalPrice(),
                purchase.getStatus(),
                purchase.getCreatedAt()
        );
    }
}
