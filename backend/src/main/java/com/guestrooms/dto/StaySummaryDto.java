package com.guestrooms.dto;

import com.guestrooms.model.StayStatus;

import java.math.BigDecimal;
import java.time.LocalDate;

public record StaySummaryDto(
        Long id,
        Long guestId,
        String guestName,
        String guestPhone,
        Long roomId,
        String roomName,
        LocalDate startDate,
        LocalDate endDate,
        StayStatus status,
        BigDecimal agreementDeposit,
        BigDecimal agreementRent,
        String comments,
        DepositSummaryDto deposit,
        MonthlyStatusDto currentRent,
        MonthlyStatusDto currentElectricity
) {}
