
package com.flashcart.flashcart.service;

import org.springframework.transaction.annotation.Transactional;
import com.flashcart.flashcart.entity.InventoryOutbox;
import com.flashcart.flashcart.entity.OutboxEventType;
import com.flashcart.flashcart.entity.OutboxStatus;
import com.flashcart.flashcart.entity.Product;
import com.flashcart.flashcart.repository.InventoryOutboxRepository;
import com.flashcart.flashcart.repository.ProductRepository;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;

@Component
public class InventoryOutboxProcessor {

    private final InventoryOutboxRepository outboxRepository;
    private final ProductRepository productRepository;
    private final RedisInventoryService redisInventoryService;

    public InventoryOutboxProcessor(
            InventoryOutboxRepository outboxRepository,
            ProductRepository productRepository,
            RedisInventoryService redisInventoryService) {

        this.outboxRepository = outboxRepository;
        this.productRepository = productRepository;
        this.redisInventoryService = redisInventoryService;
    }

    @Scheduled(fixedDelay = 5000)
    @Transactional
    public void processPendingEvents() {

        List<InventoryOutbox> events =
                outboxRepository.findPendingEventsForProcessing();

        for (InventoryOutbox event : events) {
            try {
                if (event.getEventType() == OutboxEventType.DELETE) {

                    redisInventoryService.deleteStock(event.getProductId());

                } else {

                    Product product = productRepository
                            .findById(event.getProductId())
                            .orElseThrow(() -> new IllegalStateException(
                                    "Product not found: " + event.getProductId()
                            ));

                    redisInventoryService.updateStock(
                            product.getId(),
                            product.getStock()
                    );
                }

                event.setStatus(OutboxStatus.PROCESSED);
                event.setProcessedAt(LocalDateTime.now());
                event.setLastError(null);

            } catch (Exception e) {

                event.setAttempts(event.getAttempts() + 1);
                event.setLastError(e.getMessage());

                if (event.getAttempts() >= 5) {
                    event.setStatus(OutboxStatus.FAILED);
                }
            }

            outboxRepository.save(event);
        }
    }
}
