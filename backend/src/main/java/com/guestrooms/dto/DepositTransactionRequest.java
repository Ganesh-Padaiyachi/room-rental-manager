package com.guestrooms.dto;

import com.guestrooms.model.DepositTransactionType;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.time.LocalDate;

public record DepositTransactionRequest(
        @NotNull DepositTransactionType type,
        @NotNull BigDecimal amount,
        LocalDate transactionDate,
        String notes
) {}
