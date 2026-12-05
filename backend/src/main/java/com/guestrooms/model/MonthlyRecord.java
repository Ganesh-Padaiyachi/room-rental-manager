package com.guestrooms.model;

import com.fasterxml.jackson.annotation.JsonProperty;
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
import jakarta.persistence.UniqueConstraint;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "monthly_records", uniqueConstraints = {
        @UniqueConstraint(columnNames = {"stay_id", "billing_year", "billing_month", "charge_type"})
})
public class MonthlyRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "stay_id")
    private Stay stay;

    @JsonProperty("year")
    @Column(name = "billing_year", nullable = false)
    private int year;

    @JsonProperty("month")
    @Column(name = "billing_month", nullable = false)
    private int billingMonth;

    @Enumerated(EnumType.STRING)
    @Column(name = "charge_type", nullable = false)
    private ChargeType chargeType;

    @Column(name = "expected_amount")
    private BigDecimal expectedAmount;

    @Column(nullable = false)
    private boolean paid = false;

    @Column(name = "payment_date")
    private LocalDate paymentDate;

    @Column(name = "payment_notes", length = 4000)
    private String paymentNotes;

    @Column(name = "sub_meter_units")
    private Integer subMeterUnits;

    @Column(name = "meter_reading_notes", length = 2000)
    private String meterReadingNotes;

    @Column(name = "combined_with_note", length = 500)
    private String combinedWithNote;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Stay getStay() {
        return stay;
    }

    public void setStay(Stay stay) {
        this.stay = stay;
    }

    public int getYear() {
        return year;
    }

    public void setYear(int year) {
        this.year = year;
    }

    public int getBillingMonth() {
        return billingMonth;
    }

    public void setBillingMonth(int billingMonth) {
        this.billingMonth = billingMonth;
    }

    public ChargeType getChargeType() {
        return chargeType;
    }

    public void setChargeType(ChargeType chargeType) {
        this.chargeType = chargeType;
    }

    public BigDecimal getExpectedAmount() {
        return expectedAmount;
    }

    public void setExpectedAmount(BigDecimal expectedAmount) {
        this.expectedAmount = expectedAmount;
    }

    public boolean isPaid() {
        return paid;
    }

    public void setPaid(boolean paid) {
        this.paid = paid;
    }

    public LocalDate getPaymentDate() {
        return paymentDate;
    }

    public void setPaymentDate(LocalDate paymentDate) {
        this.paymentDate = paymentDate;
    }

    public String getPaymentNotes() {
        return paymentNotes;
    }

    public void setPaymentNotes(String paymentNotes) {
        this.paymentNotes = paymentNotes;
    }

    public Integer getSubMeterUnits() {
        return subMeterUnits;
    }

    public void setSubMeterUnits(Integer subMeterUnits) {
        this.subMeterUnits = subMeterUnits;
    }

    public String getMeterReadingNotes() {
        return meterReadingNotes;
    }

    public void setMeterReadingNotes(String meterReadingNotes) {
        this.meterReadingNotes = meterReadingNotes;
    }

    public String getCombinedWithNote() {
        return combinedWithNote;
    }

    public void setCombinedWithNote(String combinedWithNote) {
        this.combinedWithNote = combinedWithNote;
    }
}
