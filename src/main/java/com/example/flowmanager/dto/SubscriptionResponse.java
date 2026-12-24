package com.example.flowmanager.dto;

import java.io.Serializable;
import java.time.Instant;

public record SubscriptionResponse(
        String login,
        String type,
        Instant expiresAt
) implements Serializable {}
