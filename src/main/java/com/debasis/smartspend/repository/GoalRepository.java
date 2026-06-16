package com.debasis.smartspend.repository;

import com.debasis.smartspend.entity.Goal;
import com.debasis.smartspend.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface GoalRepository extends JpaRepository<Goal,Long> {
    List<Goal> findByUser(User user);
    Page<Goal> findByUser(User user, Pageable pageable);
    Optional<Goal> findByIdAndUser(Long id, User user);
}
