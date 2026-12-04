package com.flashcart.flashcart.repository;

import com.flashcart.flashcart.entity.Purchase;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface PurchaseRepository extends JpaRepository<Purchase, Long> {

    Optional<Purchase> findByUserIdAndIdempotencyKey(
            Long userId,
            String idempotencyKey
    );

    boolean existsByProduct_Id(Long productId);
}