package com.debasis.smartspend.service;

import com.debasis.smartspend.dto.FileDocumentDto;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;


public interface FileStorageService
{
    FileDocumentDto storeFile(MultipartFile file, String username, Long transactionId) throws IOException;
    byte[] downloadFile(Long id) throws IOException;
    List<FileDocumentDto> getUserFiles(String username, int page, int size);
    void deleteFile(Long id) throws IOException;
}
