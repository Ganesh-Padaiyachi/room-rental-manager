package com.guestrooms.dto;

import com.guestrooms.model.ChargeType;

import java.math.BigDecimal;

public record MonthlyStatusDto(
        Long recordId,
        int year,
        int month,
        ChargeType chargeType,
        BigDecimal expectedAmount,
        boolean paid,
        String paymentNotes,
        Integer subMeterUnits,
        String meterReadingNotes,
        String combinedWithNote
) {}
