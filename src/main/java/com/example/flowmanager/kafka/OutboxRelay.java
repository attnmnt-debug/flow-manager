package com.example.flowmanager.kafka;


import com.example.flowmanager.entity.OutboxEvent;
import com.example.flowmanager.service.OutboxBatchService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Component
@RequiredArgsConstructor
@Slf4j
public class OutboxRelay {

    private final OutboxBatchService outboxBatchService;
    private final KafkaTemplate<String, String> kafkaTemplate;

    @Scheduled(fixedDelay = 2000)
    public void publishPendingEvents() {
        List<OutboxEvent> events = outboxBatchService.claimBatch(50);
        if (events.isEmpty()) {
            return;
        }

        List<UUID> publishedIds = new ArrayList<>();

        for (OutboxEvent event : events) {
            try {
                kafkaTemplate.send(event.getTopic(), event.getMessageKey(), event.getPayload()).get();
                publishedIds.add(event.getId());
                log.info("Задача из Outbox {} отправлена в топик {}", event.getId(), event.getTopic());
            } catch (Exception e) {
                log.error("Ошибка отправки из Outbox {} в Kafka: {}", event.getId(), e.getMessage());
            }
        }

        outboxBatchService.markAsPublished(publishedIds);
    }
}
