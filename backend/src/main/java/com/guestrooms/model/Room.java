package com.guestrooms.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "rooms")
public class Room {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String name;

    @Column(name = "sort_order", nullable = false)
    private int sortOrder = 0;

    @Column(name = "main_meter_id")
    private String mainMeterId;

    @Column(name = "sub_meter_id")
    private String subMeterId;

    @Column(name = "electricity_account")
    private String electricityAccount;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public int getSortOrder() {
        return sortOrder;
    }

    public void setSortOrder(int sortOrder) {
        this.sortOrder = sortOrder;
    }

    public String getMainMeterId() {
        return mainMeterId;
    }

    public void setMainMeterId(String mainMeterId) {
        this.mainMeterId = mainMeterId;
    }

    public String getSubMeterId() {
        return subMeterId;
    }

    public void setSubMeterId(String subMeterId) {
        this.subMeterId = subMeterId;
    }

    public String getElectricityAccount() {
        return electricityAccount;
    }

    public void setElectricityAccount(String electricityAccount) {
        this.electricityAccount = electricityAccount;
    }
}
