package com.guestrooms.repository;

import com.guestrooms.model.DepositTransaction;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface DepositTransactionRepository extends JpaRepository<DepositTransaction, Long> {
    List<DepositTransaction> findByStayIdOrderByTransactionDateAscIdAsc(Long stayId);
}
