package com.guestrooms.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "cancelled_agreements")
public class CancelledAgreement {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "guest_name", nullable = false)
    private String guestName;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "room_id")
    private Room room;

    @Column(name = "agreement_deposit", nullable = false)
    private BigDecimal agreementDeposit = BigDecimal.ZERO;

    @Column(name = "agreement_rent", nullable = false)
    private BigDecimal agreementRent = BigDecimal.ZERO;

    @Column(name = "deposit_history", length = 4000)
    private String depositHistory;

    @Column(name = "refund_notes", length = 2000)
    private String refundNotes;

    @Column(name = "cancelled_date")
    private LocalDate cancelledDate;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getGuestName() {
        return guestName;
    }

    public void setGuestName(String guestName) {
        this.guestName = guestName;
    }

    public Room getRoom() {
        return room;
    }

    public void setRoom(Room room) {
        this.room = room;
    }

    public BigDecimal getAgreementDeposit() {
        return agreementDeposit;
    }

    public void setAgreementDeposit(BigDecimal agreementDeposit) {
        this.agreementDeposit = agreementDeposit;
    }

    public BigDecimal getAgreementRent() {
        return agreementRent;
    }

    public void setAgreementRent(BigDecimal agreementRent) {
        this.agreementRent = agreementRent;
    }

    public String getDepositHistory() {
        return depositHistory;
    }

    public void setDepositHistory(String depositHistory) {
        this.depositHistory = depositHistory;
    }

    public String getRefundNotes() {
        return refundNotes;
    }

    public void setRefundNotes(String refundNotes) {
        this.refundNotes = refundNotes;
    }

    public LocalDate getCancelledDate() {
        return cancelledDate;
    }

    public void setCancelledDate(LocalDate cancelledDate) {
        this.cancelledDate = cancelledDate;
    }
}
