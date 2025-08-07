package com.debasis.smartspend.repository;

import com.debasis.smartspend.entity.RecurringTransaction;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;

public interface RecurringTransactionRepository  extends JpaRepository<RecurringTransaction, Long> {
    List<RecurringTransaction> findByActiveTrueAndStartDateBefore(LocalDate today);
    List<RecurringTransaction> findByActiveTrue();
}
