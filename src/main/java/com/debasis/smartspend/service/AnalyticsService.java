package com.debasis.smartspend.service;

import com.debasis.smartspend.dto.CategorySpendingDto;
import com.debasis.smartspend.dto.MonthlySummaryDto;

import java.time.YearMonth;
import java.util.List;

public interface AnalyticsService {
    MonthlySummaryDto getMonthlySummary(Long userId, YearMonth month);

    List<CategorySpendingDto> getCategoryWiseSpending(Long userId, YearMonth month);
}
