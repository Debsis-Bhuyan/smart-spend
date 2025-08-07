package com.debasis.smartspend.repository;

import com.debasis.smartspend.entity.FileDocument;
import com.debasis.smartspend.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface FileDocumentRepository extends JpaRepository<FileDocument, Long> {
    List<FileDocument> findByUser(User user);
}
