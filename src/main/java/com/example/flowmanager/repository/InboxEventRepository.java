package com.example.flowmanager.repository;

import com.example.flowmanager.entity.InboxEvent;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.UUID;

public interface InboxEventRepository extends JpaRepository<InboxEvent, UUID> {


    @Modifying
    @Query(value = """
            INSERT INTO inbox_events (event_id, processed_at)
            VALUES (:eventId, :processedAt)
            ON CONFLICT (event_id) DO NOTHING 
            """, nativeQuery = true)
    int insertIfAbsent(@Param("eventId") UUID eventId, @Param("processedAt") Instant processedAt);
}
