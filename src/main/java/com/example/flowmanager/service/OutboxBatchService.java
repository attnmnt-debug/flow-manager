package com.example.flowmanager.service;


import com.example.flowmanager.entity.OutboxEvent;
import com.example.flowmanager.repository.OutboxEventRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class OutboxBatchService {

    private static final Duration LOCK_DURATION = Duration.ofSeconds(30);
    private final OutboxEventRepository outboxEventRepository;

    @Transactional
    public List<OutboxEvent> claimBatch(int limit) {
        Instant now = Instant.now();
        List<OutboxEvent> events = outboxEventRepository.findReadyForClaim(now, limit);
        Instant lockUntil = now.plus(LOCK_DURATION);
        events.forEach(event -> event.setLockedUntil(lockUntil));
        return events;
    }

    @Transactional
    public void markAsPublished(List<UUID> ids) {
        if (!ids.isEmpty()) {
            outboxEventRepository.markAsPublished(ids, Instant.now());
        }
    }
}
