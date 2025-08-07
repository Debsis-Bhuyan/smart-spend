package com.debasis.smartspend.serviceImpl;

import com.debasis.smartspend.dto.RecurringTransactionDto;
import com.debasis.smartspend.entity.Recurrence;
import com.debasis.smartspend.entity.RecurringTransaction;
import com.debasis.smartspend.entity.TransactionType;
import com.debasis.smartspend.entity.User;
import com.debasis.smartspend.mapper.RecurringTransactionMapper;
import com.debasis.smartspend.repository.RecurringTransactionRepository;
import com.debasis.smartspend.repository.UserRepository;
import com.debasis.smartspend.service.RecurringTransactionService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class RecurringTransactionServiceImpl implements RecurringTransactionService {

    private final RecurringTransactionRepository recurringTransactionRepository;
    private final UserRepository userRepository;
    private final RecurringTransactionMapper mapper;

    @Override
    public RecurringTransactionDto createRecurring(RecurringTransactionDto dto, String username) {
        User user = userRepository.findByEmail(username)
                .orElseThrow(() -> new UsernameNotFoundException("User not found"));

        RecurringTransaction transaction = mapper.toEntity(dto);
        transaction.setUser(user);
        transaction.setActive(true);

        RecurringTransaction saved = recurringTransactionRepository.save(transaction);
        return mapper.toDto(saved);
    }

    @Override
    public List<RecurringTransactionDto> getAllForUser(String username) {
        User user = userRepository.findByEmail(username)
                .orElseThrow(() -> new UsernameNotFoundException("User not found"));

        List<RecurringTransaction> list = recurringTransactionRepository.findAll()
                .stream()
                .filter(r -> r.getUser().getId().equals(user.getId()))
                .collect(Collectors.toList());

        return list.stream().map(mapper::toDto).collect(Collectors.toList());
    }

    @Override
    public void deactivateRecurring(Long id, String username) {
        RecurringTransaction transaction = recurringTransactionRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Recurring transaction not found"));

        if (!transaction.getUser().getEmail().equals(username)) {
            throw new AccessDeniedException("Not authorized");
        }

        transaction.setActive(false);
        recurringTransactionRepository.save(transaction);
    }
    @Override
    public RecurringTransactionDto updateRecurring(RecurringTransactionDto dto, String username) {
        RecurringTransaction existing = recurringTransactionRepository.findById(dto.getId())
                .orElseThrow(() -> new RuntimeException("Recurring transaction not found"));

        if (!existing.getUser().getEmail().equals(username)) {
            throw new AccessDeniedException("Not authorized");
        }

        // Update values
        existing.setTitle(dto.getTitle());
        existing.setAmount(dto.getAmount());
        existing.setCategory(dto.getCategory());
        existing.setDescription(dto.getDescription());
        existing.setType(TransactionType.valueOf(dto.getType().toUpperCase()));
        existing.setRecurrence(Recurrence.valueOf(dto.getRecurrence().toUpperCase()));
        existing.setStartDate(dto.getStartDate());
        existing.setEndDate(dto.getEndDate());

        RecurringTransaction saved = recurringTransactionRepository.save(existing);
        return mapper.toDto(saved);
    }
}
