package com.debasis.smartspend.mapper;

import com.debasis.smartspend.dto.RecurringTransactionDto;
import com.debasis.smartspend.entity.Recurrence;
import com.debasis.smartspend.entity.RecurringTransaction;
import com.debasis.smartspend.entity.TransactionType;
import org.springframework.stereotype.Component;

@Component
public class RecurringTransactionMapper {

    public RecurringTransaction toEntity(RecurringTransactionDto dto) {
        if (dto == null) return null;

        return RecurringTransaction.builder()
                .id(dto.getId())
                .title(dto.getTitle())
                .amount(dto.getAmount())
                .category(dto.getCategory())
                .description(dto.getDescription())
                .recurrence(Recurrence.valueOf(dto.getRecurrence().toUpperCase()))
                .startDate(dto.getStartDate())
                .endDate(dto.getEndDate())
                .type(TransactionType.valueOf(dto.getType().toUpperCase()))
                .active(dto.getActive() != null ? dto.getActive() : true)
                .build();
    }

    public RecurringTransactionDto toDto(RecurringTransaction entity) {
        if (entity == null) return null;

        return RecurringTransactionDto.builder()
                .id(entity.getId())
                .title(entity.getTitle())
                .amount(entity.getAmount())
                .category(entity.getCategory())
                .description(entity.getDescription())
                .recurrence(entity.getRecurrence().name())
                .startDate(entity.getStartDate())
                .endDate(entity.getEndDate())
                .type(entity.getType().name())
                .active(entity.getActive())
                .build();
    }
}

