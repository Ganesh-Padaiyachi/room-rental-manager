package com.guestrooms.dto;

import com.guestrooms.model.ChargeType;

import java.math.BigDecimal;
import java.time.LocalDate;

public record MonthlyStatusDto(
        Long recordId,
        int year,
        int month,
        ChargeType chargeType,
        BigDecimal expectedAmount,
        boolean paid,
        LocalDate paymentDate,
        String paymentNotes,
        Integer subMeterUnits,
        String meterReadingNotes,
        String combinedWithNote
) {}
