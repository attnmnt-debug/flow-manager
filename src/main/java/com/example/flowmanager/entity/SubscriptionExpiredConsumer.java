package com.example.flowmanager.entity;


import com.example.flowmanager.dto.SubscriptionExpiredEvent;
import com.example.flowmanager.dto.SubscriptionResponse;
import com.example.flowmanager.service.SubscriptionCacheService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.Acknowledgment;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;

@Component
@RequiredArgsConstructor
@Slf4j
public class SubscriptionExpiredConsumer {

    private final SubscriptionCacheService subscriptionCacheService;
    private final ObjectMapper objectMapper;

    @KafkaListener(topics = "${app.kafka.topics.subscription-expired}", groupId = "${spring.kafka.consumer.group-id}")
    public void onSubscriptionExpired(String rawMessage, Acknowledgment acknowledgment) {
        log.info("Получено событие об истечении подписки из Kafka: {}", rawMessage);
        try {
            SubscriptionExpiredEvent event = objectMapper.readValue(rawMessage, SubscriptionExpiredEvent.class);
            subscriptionCacheService.evictSubscriptionCache(event.login());
            acknowledgment.acknowledge();
        } catch (Exception e) {
            log.error("Ошибка обработки события subscription-expired: {}", rawMessage, e);
            throw new RuntimeException(e);
        }
    }
}
