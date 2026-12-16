package com.example.flowmanager.dto;

import java.util.UUID;

public record FileConversionRequestEvent(
        UUID eventId,
        String sourceBucket,
        String sourceObjectKey
) {}
