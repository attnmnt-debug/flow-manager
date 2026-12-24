package com.example.flowmanager.service;


import com.example.flowmanager.dto.FileConversionRequestEvent;
import com.example.flowmanager.dto.FileTaskResponse;
import com.example.flowmanager.enums.FileStatus;
import com.example.flowmanager.entity.FileTask;
import com.example.flowmanager.entity.OutboxEvent;
import com.example.flowmanager.repository.FileTaskRepository;
import com.example.flowmanager.repository.OutboxEventRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.ObjectMapper;

import java.time.Instant;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class TaskOutboxService {

    private final FileTaskRepository fileTaskRepository;
    private final OutboxEventRepository outboxEventRepository;
    private final ObjectMapper objectMapper;

    @Value("${app.kafka.topics.to-convert}")
    private String toConvertTopic;

    @Transactional
    public FileTaskResponse saveTaskAndOutboxAtomically(String userLogin, String originalName, String sourceBucket, String sourceObjectKey) {
        UUID taskId = UUID.randomUUID();
        Instant now = Instant.now();

        FileTask task = FileTask.builder()
                .id(taskId)
                .userLogin(userLogin)
                .originalFileName(originalName)
                .sourceBucket(sourceBucket)
                .sourceObjectKey(sourceObjectKey)
                .status(FileStatus.PROCESSING)
                .createdAt(now)
                .updatedAt(now)
                .build();
        fileTaskRepository.save(task);

        FileConversionRequestEvent requestEvent = new FileConversionRequestEvent(
                taskId,
                sourceBucket,
                sourceObjectKey
        );

        // 3. Сохраняем событие в Outbox в той же самой транзакции БД
        OutboxEvent outboxEvent = OutboxEvent.builder()
                .id(UUID.randomUUID())
                .topic(toConvertTopic)
                .messageKey(taskId.toString())
                .payload(objectMapper.writeValueAsString(requestEvent))
                .createdAt(now)
                .build();
        outboxEventRepository.save(outboxEvent);

        log.info("Создана задача {} на конвертацию файла '{}' -> поставлена в Outbox", taskId, originalName);
        return FileTaskResponse.from(task);
    }
}
