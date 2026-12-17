package com.example.flowmanager.dto;

import com.example.flowmanager.entity.FileStatus;
import com.example.flowmanager.entity.FileTask;

import java.time.Instant;
import java.util.UUID;

public record FileTaskResponse(
        UUID taskId,
        String originalFileName,
        FileStatus status,
        String errorMessage,
        Instant createdAt,
        Instant updatedAt
) {
    public static FileTaskResponse from(FileTask task) {
        return new FileTaskResponse(
                task.getId(),
                task.getOriginalFileName(),
                task.getStatus(),
                task.getErrorMessage(),
                task.getCreatedAt(),
                task.getUpdatedAt()
        );
    }
}
