package com.guestrooms.dto;

import com.guestrooms.model.ChargeType;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.time.LocalDate;

public record MonthlyRecordRequest(
        @NotNull Long stayId,
        @NotNull int year,
        @NotNull int month,
        @NotNull ChargeType chargeType,
        BigDecimal expectedAmount,
        boolean paid,
        LocalDate paymentDate,
        String paymentNotes,
        Integer subMeterUnits,
        String meterReadingNotes,
        String combinedWithNote
) {}
