package com.flashcart.flashcart.repository;

import com.flashcart.flashcart.entity.InventoryOutbox;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface InventoryOutboxRepository
        extends JpaRepository<InventoryOutbox, Long> {

    @Query(value = """
            SELECT *
            FROM inventory_outbox
            WHERE status = 'PENDING'
            ORDER BY id ASC
            LIMIT 100
            FOR UPDATE SKIP LOCKED
            """, nativeQuery = true)
    List<InventoryOutbox> findPendingEventsForProcessing();
}