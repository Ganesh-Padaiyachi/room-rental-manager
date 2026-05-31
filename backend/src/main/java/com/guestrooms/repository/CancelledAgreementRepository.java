package com.guestrooms.repository;

import com.guestrooms.model.CancelledAgreement;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CancelledAgreementRepository extends JpaRepository<CancelledAgreement, Long> {
    List<CancelledAgreement> findAllByOrderByCancelledDateDescGuestNameAsc();
}
