package com.guestrooms.dto;

import com.guestrooms.model.StayStatus;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.time.LocalDate;

public record StayRequest(
        @NotNull String guestName,
        String guestPhone,
        @NotNull Long roomId,
        @NotNull LocalDate startDate,
        LocalDate endDate,
        @NotNull StayStatus status,
        @NotNull BigDecimal agreementDeposit,
        @NotNull BigDecimal agreementRent,
        String comments,
        String electricityMeterV1,
        String electricityMeterV2
) {}
