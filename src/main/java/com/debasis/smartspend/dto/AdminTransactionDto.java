package com.debasis.smartspend.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class AdminTransactionDto {
    private Long id;
    private String category;
    private String type;
    private double amount;
    private String description;
    private LocalDate date;
    private Long userId;
    private String userEmail;
}