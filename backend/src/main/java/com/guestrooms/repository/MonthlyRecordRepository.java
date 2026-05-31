package com.guestrooms.repository;

import com.guestrooms.model.ChargeType;
import com.guestrooms.model.MonthlyRecord;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface MonthlyRecordRepository extends JpaRepository<MonthlyRecord, Long> {
    List<MonthlyRecord> findByStayIdOrderByYearDescBillingMonthDescChargeTypeAsc(Long stayId);
    List<MonthlyRecord> findByYearAndBillingMonthOrderByStay_Room_SortOrderAsc(int year, int billingMonth);
    Optional<MonthlyRecord> findByStayIdAndYearAndBillingMonthAndChargeType(
            Long stayId, int year, int billingMonth, ChargeType chargeType);
}
