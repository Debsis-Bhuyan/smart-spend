package com.debasis.smartspend.repository;

import com.debasis.smartspend.entity.RecurringTransaction;
import com.debasis.smartspend.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;

public interface RecurringTransactionRepository  extends JpaRepository<RecurringTransaction, Long> {
    List<RecurringTransaction> findByActiveTrueAndStartDateBefore(LocalDate today);
    List<RecurringTransaction> findByActiveTrue();
    Page<RecurringTransaction> findByUser(User user, Pageable pageable);
}
