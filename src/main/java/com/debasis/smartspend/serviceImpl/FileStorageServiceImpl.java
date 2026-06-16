package com.debasis.smartspend.serviceImpl;


import com.debasis.smartspend.dto.FileDocumentDto;
import com.debasis.smartspend.entity.FileDocument;
import com.debasis.smartspend.entity.Transaction;
import com.debasis.smartspend.entity.User;
import com.debasis.smartspend.repository.FileDocumentRepository;
import com.debasis.smartspend.repository.TransactionRepository;
import com.debasis.smartspend.repository.UserRepository;
import com.debasis.smartspend.service.FileStorageService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class FileStorageServiceImpl implements FileStorageService {

    private final FileDocumentRepository fileRepo;
    private final UserRepository userRepo;
    private final TransactionRepository transactionRepo;

    @Value("${app.upload.dir}")
    private String uploadDir;

    @Override
    public FileDocumentDto storeFile(MultipartFile file, String username, Long transactionId) throws IOException {
        User user = userRepo.findByEmail(username)
                .orElseThrow(() -> new RuntimeException("User not found"));

        String fileName = System.currentTimeMillis() + "_" + file.getOriginalFilename();
        Path filePath = Paths.get(uploadDir, fileName);

        Files.copy(file.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);

        Transaction transaction = null;
        if (transactionId != null) {
            transaction = transactionRepo.findById(transactionId).orElse(null);
        }

        FileDocument doc = FileDocument.builder()
                .fileName(fileName)
                .fileType(file.getContentType())
                .filePath(filePath.toString())
                .uploadedAt(LocalDateTime.now())
                .user(user)
                .transaction(transaction)
                .build();

        fileRepo.save(doc);

        return mapToDto(doc);
    }

    @Override
    public byte[] downloadFile(Long id) throws IOException {
        FileDocument doc = fileRepo.findById(id)
                .orElseThrow(() -> new FileNotFoundException("File not found"));

        return Files.readAllBytes(Paths.get(doc.getFilePath()));
    }

    @Override
    public List<FileDocumentDto> getUserFiles(String username, int page, int size) {
        User user = userRepo.findByEmail(username)
                .orElseThrow(() -> new RuntimeException("User not found"));

        Pageable pageable = PageRequest.of(page, size);
        return fileRepo.findByUser(user, pageable)
                .stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    @Override
    public void deleteFile(Long id) throws IOException {
        FileDocument doc = fileRepo.findById(id)
                .orElseThrow(() -> new FileNotFoundException("File not found"));

        Files.deleteIfExists(Paths.get(doc.getFilePath()));
        fileRepo.delete(doc);
    }

    private FileDocumentDto mapToDto(FileDocument doc) {
        return FileDocumentDto.builder()
                .id(doc.getId())
                .fileName(doc.getFileName())
                .fileType(doc.getFileType())
                .filePath(doc.getFilePath())
                .uploadedAt(doc.getUploadedAt())
                .build();
    }
}