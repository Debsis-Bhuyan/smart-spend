package com.debasis.smartspend.controller;

import com.debasis.smartspend.dto.ApiResponse;
import com.debasis.smartspend.dto.FileDocumentDto;
import com.debasis.smartspend.service.FileStorageService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

@RestController
@RequestMapping("/api/files")
@RequiredArgsConstructor
public class FileDocumentController {

    private final FileStorageService fileStorageService;

    @PostMapping("/upload")
    public ResponseEntity<ApiResponse<FileDocumentDto>> uploadFile(
            @RequestParam("file") MultipartFile file,
            @RequestParam(value = "transactionId", required = false) Long transactionId,
            @AuthenticationPrincipal UserDetails userDetails) throws IOException {
        FileDocumentDto dto = fileStorageService.storeFile(file, userDetails.getUsername(), transactionId);
        ApiResponse<FileDocumentDto> response = ApiResponse.<FileDocumentDto>builder()
                .success(true)
                .message("File uploaded successfully")
                .data(dto)
                .build();
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{id}")
    public ResponseEntity<byte[]> downloadFile(@PathVariable Long id) throws IOException {
        byte[] fileData = fileStorageService.downloadFile(id);
        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .body(fileData);
    }

    @GetMapping("/user")
    public ResponseEntity<ApiResponse<List<FileDocumentDto>>> getUserFiles(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @AuthenticationPrincipal UserDetails user
    ) {
        List<FileDocumentDto> files = fileStorageService.getUserFiles(user.getUsername(), page, size);
        ApiResponse<List<FileDocumentDto>> response = ApiResponse.<List<FileDocumentDto>>builder()
                .success(true)
                .message("User files retrieved successfully")
                .data(files)
                .build();
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteFile(@PathVariable Long id) throws IOException {
        fileStorageService.deleteFile(id);
        ApiResponse<Void> response = ApiResponse.<Void>builder()
                .success(true)
                .message("File deleted successfully")
                .build();
        return ResponseEntity.ok(response);
    }
}
