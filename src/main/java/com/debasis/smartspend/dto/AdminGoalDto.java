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
public class AdminGoalDto {
    private Long id;
    private String title;
    private double targetAmount;
    private double currentAmount;
    private LocalDate deadline;
    private Long userId;
    private String userEmail;
}
