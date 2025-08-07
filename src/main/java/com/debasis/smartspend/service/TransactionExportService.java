package com.debasis.smartspend.service;

import com.debasis.smartspend.entity.User;

import java.time.LocalDate;

public interface TransactionExportService {
    byte[] exportTransactionsToPdf(User user, LocalDate start, LocalDate end);
    byte[] exportTransactionsToCsv(User user, LocalDate start, LocalDate end);
}
