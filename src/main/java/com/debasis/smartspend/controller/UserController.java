package com.debasis.smartspend.controller;

import com.debasis.smartspend.entity.User;
import com.debasis.smartspend.exception.ResourceNotFoundException;
import com.debasis.smartspend.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.security.Principal;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class UserController {
    private final UserRepository userRepository;

    @PutMapping("/users/budget-limit")
    public ResponseEntity<?> updateBudgetLimit(@RequestParam Double newLimit, Principal principal) {
        String username = principal.getName();
        User user = userRepository.findByEmail(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        user.setBudgetLimit(newLimit);
        userRepository.save(user);
        return ResponseEntity.ok("Budget limit updated to ₹" + newLimit);
    }
}
