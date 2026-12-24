package com.example.flowmanager.client;

import com.example.flowmanager.dto.SubscriptionResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "subscription-service")
public interface SubscriptionClient {

    @GetMapping("/api/subscriptions/{login}")
    SubscriptionResponse getSubscriptions(@PathVariable("login") String login);
}
