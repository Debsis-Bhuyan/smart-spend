package com.debasis.smartspend.controller;

import com.debasis.smartspend.dto.CategorySpendingDto;
import com.debasis.smartspend.dto.MonthlySummaryDto;
import com.debasis.smartspend.service.AnalyticsService;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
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

    @GetMapping("/monthly-summary")
    public MonthlySummaryDto getMonthlySummary(
            @RequestParam Long userId,
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM") YearMonth month
    ) {
        return analyticsService.getMonthlySummary(userId, month);
    }

    @GetMapping("/category-spending")
    public List<CategorySpendingDto> getCategorySpending(
            @RequestParam Long userId,
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM") YearMonth month
    ) {
        return analyticsService.getCategoryWiseSpending(userId, month);
    }
}
