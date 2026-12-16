package com.example.flowmanager.dto;

import java.util.UUID;

public record FileConversionResultEvent(
        UUID eventId,
        String sourceBucket,
        String sourceObjectKey,
        String status,
        String targetBucket,
        String targetObjectKey,
        String errorMessage
) {}
