package com.debasis.smartspend.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Entity
@Table(name = "recurring_transactions")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RecurringTransaction {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String title;

    private Double amount;

    @Enumerated(EnumType.STRING)
    private TransactionType type; // INCOME, EXPENSE

    private String category;

    private String description;

    @Enumerated(EnumType.STRING)
    private Recurrence recurrence; // DAILY, WEEKLY, MONTHLY

    private LocalDate startDate;

    private LocalDate endDate; // optional

    private Boolean active = true;

    @ManyToOne
    @JoinColumn(name = "user_id")
    private User user;
}
