package com.example.flowmanager.controller;


import com.example.flowmanager.dto.FileTaskResponse;
import com.example.flowmanager.service.FileFlowService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.awt.*;
import java.nio.charset.StandardCharsets;
import java.util.UUID;

@RestController
@RequiredArgsConstructor
@RequestMapping("api/files")
public class FileController {

    private final FileFlowService fileFlowService;

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<FileTaskResponse> uploadFile(@RequestParam("file") MultipartFile file) {
        FileTaskResponse response = fileFlowService.submitFileForConversion(file);
        return ResponseEntity.status(HttpStatus.ACCEPTED).body(response);
    }

    @GetMapping("/{taskId}")
    public ResponseEntity<FileTaskResponse> getStatus(@PathVariable UUID taskId) {
        return ResponseEntity.ok(fileFlowService.getTaskStatus(taskId));
    }

    @GetMapping("/{taskId}/download")
    public ResponseEntity<byte[]> downloadPdf(@PathVariable UUID taskId) {
        FileFlowService.DownloadedPdf pdf = fileFlowService.downloadConvertedPdf(taskId);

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
}
