package com.debasis.smartspend.service;

import com.debasis.smartspend.dto.AdminGoalDto;
import com.debasis.smartspend.dto.AdminTransactionDto;
import com.debasis.smartspend.dto.AdminUserDto;

import java.util.List;

public interface AdminService {
    List<AdminUserDto> getAllUsers();
    List<AdminTransactionDto> getAllTransactions();
    List<AdminGoalDto> getAllGoals();
}
