package com.guestrooms.controller;

import com.guestrooms.dto.*;
import com.guestrooms.model.*;
import com.guestrooms.service.GuestRoomsService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
public class ApiController {

    private final GuestRoomsService service;

    public ApiController(GuestRoomsService service) {
        this.service = service;
    }

    @GetMapping("/rooms")
    public List<Room> rooms() {
        return service.listRooms();
    }

    @GetMapping("/dashboard")
    public List<StaySummaryDto> dashboard() {
        return service.listActiveStays();
    }

    @GetMapping("/stays")
    public List<StaySummaryDto> stays(@RequestParam(required = false) String status) {
        if ("ALL".equalsIgnoreCase(status)) {
            return service.listAllStays();
        }
        return service.listActiveStays();
    }

    @GetMapping("/stays/{id}")
    public StaySummaryDto stay(@PathVariable Long id) {
        return service.getStay(id);
    }

    @PostMapping("/stays")
    public StaySummaryDto createStay(@Valid @RequestBody StayRequest request) {
        return service.createStay(request);
    }

    @PutMapping("/stays/{id}")
    public StaySummaryDto updateStay(@PathVariable Long id, @Valid @RequestBody StayRequest request) {
        return service.updateStay(id, request);
    }

    @DeleteMapping("/stays/{id}")
    public void deleteStay(@PathVariable Long id) {
        service.deleteStay(id);
    }

    @GetMapping("/stays/{id}/deposits")
    public List<DepositTransaction> deposits(@PathVariable Long id) {
        return service.listDeposits(id);
    }

    @PostMapping("/stays/{id}/deposits")
    public DepositTransaction addDeposit(@PathVariable Long id, @Valid @RequestBody DepositTransactionRequest request) {
        return service.addDeposit(id, request);
    }

    @DeleteMapping("/stays/{id}/deposits/{txId}")
    public void deleteDeposit(@PathVariable Long id, @PathVariable Long txId) {
        service.deleteDeposit(id, txId);
    }

    @GetMapping("/stays/{id}/monthly")
    public List<MonthlyRecord> monthly(@PathVariable Long id) {
        return service.listMonthlyRecords(id);
    }

    @PutMapping("/monthly")
    public MonthlyRecord upsertMonthly(@Valid @RequestBody MonthlyRecordRequest request) {
        return service.upsertMonthlyRecord(request);
    }

    @GetMapping("/matrix")
    public RentMatrixDto matrix(
            @RequestParam(defaultValue = "2025") int fromYear,
            @RequestParam(defaultValue = "10") int fromMonth,
            @RequestParam(defaultValue = "2026") int toYear,
            @RequestParam(defaultValue = "7") int toMonth) {
        return service.buildMatrix(fromYear, fromMonth, toYear, toMonth);
    }

    @GetMapping("/contacts")
    public List<RoomContact> contacts() {
        return service.listContacts();
    }

    @GetMapping("/cancelled")
    public List<CancelledAgreement> cancelled() {
        return service.listCancelled();
    }
}
