package com.debasis.smartspend.dto;

import com.debasis.smartspend.entity.TransactionType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TransactionDto {
    private Long id;
    private Double amount;
    private TransactionType type;
    private String category;
    private String description;
    private LocalDate date;
    private Long userId;
}
