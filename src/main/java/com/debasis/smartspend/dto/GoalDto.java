package com.debasis.smartspend.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class GoalDto {
    private Long id;
    private String name;
    private Double targetAmount;
    private Double currentAmount;
    private LocalDate targetDate;
    private Boolean status=false;
}
