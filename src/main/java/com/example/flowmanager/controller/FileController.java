package com.example.flowmanager.controller;


import com.example.flowmanager.dto.FileTaskResponse;
import com.example.flowmanager.service.FileFlowService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.bind.annotation.RequestHeader;

import java.awt.*;
import java.nio.charset.StandardCharsets;
import java.util.UUID;

@RestController
@RequiredArgsConstructor
@RequestMapping("api/files")
public class FileController {

    private final FileFlowService fileFlowService;

    @GetMapping("/{taskId}")
    public ResponseEntity<FileTaskResponse> getStatus(
            @RequestHeader("X-User-Login") String userLogin,
            @PathVariable UUID taskId) {
        return ResponseEntity.ok(fileFlowService.getTaskStatus(userLogin, taskId));
    }

    @GetMapping("/{taskId}/download")
    public ResponseEntity<byte[]> downloadPdf(
            @RequestHeader("X-User-Login") String userLogin,
            @PathVariable UUID taskId) {
        FileFlowService.DownloadedPdf pdf = fileFlowService.downloadConvertedPdf(userLogin, taskId);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_PDF);
        headers.setContentDisposition(
                ContentDisposition.attachment()
                        .filename(pdf.fileName(), StandardCharsets.UTF_8)
                        .build()
        );

        return ResponseEntity.ok()
                .headers(headers)
                .body(pdf.content());
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<FileTaskResponse> uploadFile(
            @RequestHeader("X-User-Login") String userLogin,
            @RequestParam("file") MultipartFile file) {
        FileTaskResponse response = fileFlowService.submitFileForConversion(userLogin, file);
        return ResponseEntity.status(HttpStatus.ACCEPTED).body(response);
    }
}
