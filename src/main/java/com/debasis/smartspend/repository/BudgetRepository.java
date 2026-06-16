package com.debasis.smartspend.repository;

import com.debasis.smartspend.entity.Budget;
import com.debasis.smartspend.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface BudgetRepository extends JpaRepository<Budget, Long> {
    Optional<Budget> findByUserAndMonthAndYearAndCategory(User user, int month, int year,String category );
    Optional<Budget> findByIdAndUser(Long id,User user);
    List<Budget> findByUser(User user);
    Page<Budget> findByUser(User user, Pageable pageable);
}
