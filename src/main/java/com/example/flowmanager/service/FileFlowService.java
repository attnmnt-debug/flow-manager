package com.example.flowmanager.service;


import com.example.flowmanager.dto.FileTaskResponse;
import com.example.flowmanager.dto.SubscriptionResponse;
import com.example.flowmanager.enums.FileStatus;
import com.example.flowmanager.entity.FileTask;
import com.example.flowmanager.repository.FileTaskRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.time.Instant;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class FileFlowService {

    private static final long MAX_FREE_FILE_SIZE = 100L * 1024 * 1024;

    private final FileTaskRepository fileTaskRepository;
    private final MinioStorageService minioStorageService;
    private final TaskOutboxService taskOutboxService;
    private final SubscriptionCacheService subscriptionCacheService;

    public FileTaskResponse submitFileForConversion(String userLogin, MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("Файл не должен быть пустым");
        }

        SubscriptionResponse subscription = subscriptionCacheService.getUserSubscription(userLogin);
        boolean isActivePaid = "PAID".equalsIgnoreCase(subscription.type())
                && subscription.expiresAt() != null
                && subscription.expiresAt().isAfter(Instant.now());

        if (!isActivePaid && file.getSize() > MAX_FREE_FILE_SIZE) {
            throw new IllegalArgumentException(
                    "Превышен лимит 100МБ для бесплатной подписки (FREE). Оформите PAID-подписку для загрузки больших файлов."
            );
        }

        String sourceObjectKey = minioStorageService.uploadInputFile(file);
        String sourceBucket = minioStorageService.getInputBucket();
        String originalName = file.getOriginalFilename() !=null ? file.getOriginalFilename() : "unknown";

        return taskOutboxService.saveTaskAndOutboxAtomically(userLogin, originalName,sourceBucket, sourceObjectKey);
    }

    @Transactional(readOnly = true)
    public FileTaskResponse getTaskStatus(String userLogin, UUID taskId) {
        FileTask task = fileTaskRepository.findByIdAndUserLogin(taskId, userLogin)
                .orElseThrow(() -> new IllegalArgumentException("Задача с ID " + taskId + " не найдена"));
        return FileTaskResponse.from(task);
    }


    @Transactional(readOnly = true)
    public DownloadedPdf downloadConvertedPdf(String userLogin, UUID taskId) {
        FileTask task = fileTaskRepository.findByIdAndUserLogin(taskId, userLogin)
                .orElseThrow(() -> new IllegalArgumentException("Задача с ID " + taskId + "не найдена"));

        if (task.getStatus() == FileStatus.PROCESSING) {
            throw new IllegalStateException("Файл еще находится в обработке. Попробуйте позже");
        }
        if (task.getStatus() == FileStatus.FAILED) {
            throw new IllegalStateException("Конвертация завершилась с ошибкой: " + task.getErrorMessage());
        }

        byte[] pdfBytes = minioStorageService.downloadFile(task.getTargetBucket(), task.getTargetObjectKey());
        String pdfFileName = buildDownloadFileName(task.getOriginalFileName());

        return new DownloadedPdf(pdfFileName, pdfBytes);
    }

    private String buildDownloadFileName(String originalFileName) {
        int dotIndex = originalFileName.lastIndexOf('.');
        String baseName = (dotIndex > 0) ? originalFileName.substring(0, dotIndex) : originalFileName;
        return baseName + ".pdf";
    }

    // Вспомогательный record для передачи имени файла и его байтов в контроллер
    public record DownloadedPdf(String fileName, byte[] content) {
    }
}
