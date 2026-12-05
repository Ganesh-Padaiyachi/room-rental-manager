package com.guestrooms.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public record MatrixCellDto(
        Long stayId,
        Long recordId,
        boolean paid,
        LocalDate paymentDate,
        BigDecimal expectedAmount,
        String displayText,
        Integer subMeterUnits
) {}
