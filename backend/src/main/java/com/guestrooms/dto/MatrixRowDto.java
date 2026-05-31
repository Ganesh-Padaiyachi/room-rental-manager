package com.guestrooms.dto;

import com.guestrooms.model.ChargeType;

public record MatrixRowDto(
        String rowKey,
        String label,
        ChargeType chargeType,
        int year,
        int month
) {}
