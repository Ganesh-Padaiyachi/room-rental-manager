package com.guestrooms.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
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
@Table(name = "stays")
public class Stay {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "guest_id")
    private Guest guest;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "room_id")
    private Room room;

    @Column(name = "start_date", nullable = false)
    private LocalDate startDate;

    @Column(name = "end_date")
    private LocalDate endDate;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private StayStatus status = StayStatus.ACTIVE;

    @Column(name = "agreement_deposit", nullable = false)
    private BigDecimal agreementDeposit = BigDecimal.ZERO;

    @Column(name = "agreement_rent", nullable = false)
    private BigDecimal agreementRent = BigDecimal.ZERO;

    @Column(length = 4000)
    private String comments;

    @Column(name = "electricity_meter_v1")
    private String electricityMeterV1;

    @Column(name = "electricity_meter_v2")
    private String electricityMeterV2;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Guest getGuest() {
        return guest;
    }

    public void setGuest(Guest guest) {
        this.guest = guest;
    }

    public Room getRoom() {
        return room;
    }

    public void setRoom(Room room) {
        this.room = room;
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public void setStartDate(LocalDate startDate) {
        this.startDate = startDate;
    }

    public LocalDate getEndDate() {
        return endDate;
    }

    public void setEndDate(LocalDate endDate) {
        this.endDate = endDate;
    }

    public StayStatus getStatus() {
        return status;
    }

    public void setStatus(StayStatus status) {
        this.status = status;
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

    public String getComments() {
        return comments;
    }

    public void setComments(String comments) {
        this.comments = comments;
    }

    public String getElectricityMeterV1() {
        return electricityMeterV1;
    }

    public void setElectricityMeterV1(String electricityMeterV1) {
        this.electricityMeterV1 = electricityMeterV1;
    }

    public String getElectricityMeterV2() {
        return electricityMeterV2;
    }

    public void setElectricityMeterV2(String electricityMeterV2) {
        this.electricityMeterV2 = electricityMeterV2;
    }
}
