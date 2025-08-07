package com.debasis.smartspend.controller;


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
    public ResponseEntity<FileDocumentDto> uploadFile(
            @RequestParam("file") MultipartFile file,
            @RequestParam(value = "transactionId", required = false) Long transactionId,
            @AuthenticationPrincipal UserDetails userDetails) throws IOException {
        FileDocumentDto dto = fileStorageService.storeFile(file, userDetails.getUsername(), transactionId);
        return ResponseEntity.ok(dto);
    }

    @GetMapping("/{id}")
    public ResponseEntity<byte[]> downloadFile(@PathVariable Long id) throws IOException {
        byte[] fileData = fileStorageService.downloadFile(id);
        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .body(fileData);
    }

    @GetMapping("/user")
    public ResponseEntity<List<FileDocumentDto>> getUserFiles(@AuthenticationPrincipal UserDetails user) {
        return ResponseEntity.ok(fileStorageService.getUserFiles(user.getUsername()));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteFile(@PathVariable Long id) throws IOException {
        fileStorageService.deleteFile(id);
        return ResponseEntity.noContent().build();
    }
}
