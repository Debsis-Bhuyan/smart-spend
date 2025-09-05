package com.debasis.smartspend.dto;


import com.debasis.smartspend.entity.User;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BudgetDto {
    private Long id;
    private Integer month;
    private Integer year;
    private Double amount;
    private String category;
    private String color;
    private double spent;
    private User user;
}