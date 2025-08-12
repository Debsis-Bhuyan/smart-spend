package com.debasis.smartspend.repository;

import com.debasis.smartspend.entity.Notification;
import com.debasis.smartspend.entity.Transaction;
import com.debasis.smartspend.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface TransactionRepository extends JpaRepository<Transaction,Long> {
    List<Transaction> findByUser(User user);

    Optional<Transaction> findByIdAndUser(Long id, User user);

    Page<Transaction> findByUser(User user, Pageable pageable);
    // ✅ Filtering Query
    @Query("SELECT t FROM Transaction t WHERE t.user = :user " +
            "AND (:type IS NULL OR t.type = :type) " +
            "AND (:category IS NULL OR t.category = :category) " +
            "AND (:startDate IS NULL OR t.date >= :startDate) " +
            "AND (:endDate IS NULL OR t.date <= :endDate)")
    List<Transaction> findByUserWithFilters(User user, String type, String category,
                                            LocalDate startDate, LocalDate endDate);
    List<Transaction> findByUserAndDateBetween(User user, LocalDate startDate, LocalDate endDate);
    @Query("SELECT SUM(t.amount) FROM Transaction t WHERE t.user.id = :userId AND YEAR(t.date) = :year AND MONTH(t.date) = :month")
    Double sumAmountByUserAndMonth(@Param("userId") Long userId,
                                   @Param("year") int year,
                                   @Param("month") int month);
    List<Transaction> findTop10ByUserOrderByDateDesc(User user);

}
