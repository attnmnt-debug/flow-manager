package com.example.flowmanager.service;


import com.example.flowmanager.dto.FileConversionRequestEvent;
import com.example.flowmanager.dto.FileTaskResponse;
import com.example.flowmanager.entity.FileStatus;
import com.example.flowmanager.entity.FileTask;
import com.example.flowmanager.entity.OutboxEvent;
import com.example.flowmanager.repository.FileTaskRepository;
import com.example.flowmanager.repository.OutboxEventRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import tools.jackson.databind.ObjectMapper;

import java.time.Instant;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class FileFlowService {

    private final FileTaskRepository fileTaskRepository;
    private final MinioStorageService minioStorageService;
    private final TaskOutboxService taskOutboxService;

    public FileTaskResponse submitFileForConversion(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("Файл не должен быть пустым");
        }

        String sourceObjectKey = minioStorageService.uploadInputFile(file);
        String sourceBucket = minioStorageService.getInputBucket();
        String originalName = file.getOriginalFilename() !=null ? file.getOriginalFilename() : "unknown";

        return taskOutboxService.saveTaskAndOutboxAtomically(originalName, sourceBucket, sourceObjectKey);
    }

    @Transactional(readOnly = true)
    public FileTaskResponse getTaskStatus(UUID taskId) {
        FileTask task = fileTaskRepository.findById(taskId)
                .orElseThrow(() -> new IllegalArgumentException("Задача с ID " + taskId + " не найдена"));
        return FileTaskResponse.from(task);
    }


    @Transactional(readOnly = true)
    public DownloadedPdf downloadConvertedPdf(UUID taskId) {
        FileTask task = fileTaskRepository.findById(taskId)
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
