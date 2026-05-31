package com.guestrooms.dto;

import java.math.BigDecimal;

public record DepositSummaryDto(
        BigDecimal agreementDeposit,
        BigDecimal totalPaid,
        BigDecimal totalReturned,
        BigDecimal totalDeducted,
        BigDecimal pending,
        boolean fullyPaid,
        boolean fullySettled
) {}
