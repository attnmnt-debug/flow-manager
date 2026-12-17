package com.example.flowmanager.repository;

import com.example.flowmanager.entity.OutboxEvent;
import jakarta.persistence.Id;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public interface OutboxEventRepository extends JpaRepository<OutboxEvent, UUID> {

    @Query(value = """
            SELECT * FROM outbox_events
            WHERE published_at IS NULL
              AND (locked_until IS NULL OR locked_until < :now)
            ORDER BY created_at
            LIMIT :limit
            FOR UPDATE SKIP LOCKED
            """, nativeQuery = true)
    List<OutboxEvent> findReadyForClaim(@Param("now") Instant now, @Param("limit") int limit);

    @Modifying
    @Query("""
            UPDATE OutboxEvent e
            SET e.publishedAt = :publishedAt, e.lockedUntil = null
            WHERE e.id IN :ids
            """)
    void markAsPublished(@Param("ids") List<UUID> ids, @Param("publishedAt") Instant publishedAt);
}
