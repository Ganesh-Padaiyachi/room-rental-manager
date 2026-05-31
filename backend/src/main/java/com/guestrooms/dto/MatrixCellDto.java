package com.guestrooms.dto;

import java.math.BigDecimal;

public record MatrixCellDto(
        Long stayId,
        Long recordId,
        boolean paid,
        BigDecimal expectedAmount,
        String displayText,
        Integer subMeterUnits
) {}
