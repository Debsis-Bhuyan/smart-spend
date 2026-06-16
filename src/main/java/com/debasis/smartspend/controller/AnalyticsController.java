package com.debasis.smartspend.controller;

import com.debasis.smartspend.dto.ApiResponse;
import com.debasis.smartspend.dto.CategorySpendingDto;
import com.debasis.smartspend.dto.MonthlySummaryDto;
import com.debasis.smartspend.entity.User;
import com.debasis.smartspend.security.auth.AuthenticationService;
import com.debasis.smartspend.service.AnalyticsService;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.YearMonth;
import java.util.List;

@RestController
@RequestMapping("/api/analytics")
@RequiredArgsConstructor
public class AnalyticsController {
    private final AnalyticsService analyticsService;
    private final AuthenticationService authService;

    @GetMapping("/monthly-summary")
    public ResponseEntity<ApiResponse<MonthlySummaryDto>> getMonthlySummary(
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM") YearMonth month
    ) {
        User user = authService.getCurrentUser();
        MonthlySummaryDto summary = analyticsService.getMonthlySummary(user.getId(), month);
        ApiResponse<MonthlySummaryDto> response = ApiResponse.<MonthlySummaryDto>builder()
                .success(true)
                .message("Monthly summary retrieved successfully")
                .data(summary)
                .build();
        return ResponseEntity.ok(response);
    }

    @GetMapping("/category-spending")
    public ResponseEntity<ApiResponse<List<CategorySpendingDto>>> getCategorySpending(
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM") YearMonth month
    ) {
        User user = authService.getCurrentUser();
        List<CategorySpendingDto> spending = analyticsService.getCategoryWiseSpending(user.getId(), month);
        ApiResponse<List<CategorySpendingDto>> response = ApiResponse.<List<CategorySpendingDto>>builder()
                .success(true)
                .message("Category spending retrieved successfully")
                .data(spending)
                .build();
        return ResponseEntity.ok(response);
    }
}
