package com.example.flowmanager.service;


import com.example.flowmanager.dto.FileConversionResultEvent;
import com.example.flowmanager.entity.FileStatus;
import com.example.flowmanager.entity.FileTask;
import com.example.flowmanager.repository.FileTaskRepository;
import com.example.flowmanager.repository.InboxEventRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
public class ConversionResultService {

    private final InboxEventRepository inboxEventRepository;
    private final FileTaskRepository fileTaskRepository;

    @Transactional
    public void handleConversionResult(FileConversionResultEvent result) {
        int inserted = inboxEventRepository.insertIfAbsent(result.eventId(), Instant.now());
        if (inserted == 0) {
            log.warn("Ответ по событию {} уже был обработан ранее (Inbox). Пропускаем дубль.", result.eventId());
            return;
        }

        Optional<FileTask> optionalTask = fileTaskRepository.findById(result.eventId());
        if (optionalTask.isEmpty()) {
            log.warn("Задача не найдена в БД для eventId: {}. Возможно, это старое или чужое событие — пропускаем.", result.eventId());
            return;
        }
        FileTask task = optionalTask.get();

        if("SUCCESS".equalsIgnoreCase(result.status())) {
            task.setStatus(FileStatus.COMPLETED);
            task.setTargetBucket(result.targetBucket());
            task.setTargetObjectKey(result.targetObjectKey());
            log.info("Задача {} успешно завершена! Готовый PDF: {}/{}", task.getId(), result.targetBucket(), result.targetObjectKey());
        } else {
            task.setStatus(FileStatus.FAILED);
            task.setErrorMessage(result.errorMessage());
            log.warn("Задача {} завершилась с ошибкой: {}", task.getId(), result.errorMessage());
        }

        task.setUpdatedAt(Instant.now());
        fileTaskRepository.save(task);
    }
}
