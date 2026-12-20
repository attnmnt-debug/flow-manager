package com.example.flowmanager.service;


import com.example.flowmanager.client.SubscriptionClient;
import com.example.flowmanager.dto.SubscriptionResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class SubscriptionCacheService {

    private final SubscriptionClient subscriptionClient;

    @Cacheable(value = "subscriptions", key = "#login")
    public SubscriptionResponse getUserSubscription(String login) {
        log.info("Кеш Redis пуст для пользователя '{}'. Запрашиваем подписку в subscription-service по Feign...", login);
        return subscriptionClient.getSubscriptions(login);
    }

    @CacheEvict(value = "subscriptions", key = "#login")
    public void evictSubscriptionCache(String login) {
        log.info("Кеш Redis для пользователя '{}' очень по событию из Kafka!", login);
    }
}
