package com.debasis.smartspend.service;

import com.debasis.smartspend.dto.AdminGoalDto;
import com.debasis.smartspend.dto.AdminTransactionDto;
import com.debasis.smartspend.dto.AdminUserDto;

import java.util.List;

public interface AdminService {
    List<AdminUserDto> getAllUsers(int page, int size);
    List<AdminTransactionDto> getAllTransactions(int page, int size);
    List<AdminGoalDto> getAllGoals(int page, int size);
}
