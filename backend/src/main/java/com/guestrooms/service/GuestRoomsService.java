package com.guestrooms.service;

import com.guestrooms.dto.*;
import com.guestrooms.model.*;
import com.guestrooms.repository.*;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.TextStyle;
import java.util.*;

@Service
public class GuestRoomsService {

    private final RoomRepository roomRepository;
    private final GuestRepository guestRepository;
    private final StayRepository stayRepository;
    private final DepositTransactionRepository depositRepository;
    private final MonthlyRecordRepository monthlyRecordRepository;
    private final RoomContactRepository roomContactRepository;
    private final CancelledAgreementRepository cancelledAgreementRepository;

    public GuestRoomsService(
            RoomRepository roomRepository,
            GuestRepository guestRepository,
            StayRepository stayRepository,
            DepositTransactionRepository depositRepository,
            MonthlyRecordRepository monthlyRecordRepository,
            RoomContactRepository roomContactRepository,
            CancelledAgreementRepository cancelledAgreementRepository) {
        this.roomRepository = roomRepository;
        this.guestRepository = guestRepository;
        this.stayRepository = stayRepository;
        this.depositRepository = depositRepository;
        this.monthlyRecordRepository = monthlyRecordRepository;
        this.roomContactRepository = roomContactRepository;
        this.cancelledAgreementRepository = cancelledAgreementRepository;
    }

    public List<Room> listRooms() {
        return roomRepository.findAllByOrderBySortOrderAscNameAsc();
    }

    public List<StaySummaryDto> listActiveStays() {
        return stayRepository.findByStatusOrderByRoom_SortOrderAsc(StayStatus.ACTIVE).stream()
                .map(this::toSummary)
                .toList();
    }

    public List<StaySummaryDto> listAllStays() {
        return stayRepository.findAllByOrderByRoom_SortOrderAscStartDateDesc().stream()
                .map(this::toSummary)
                .toList();
    }

    public StaySummaryDto getStay(Long id) {
        return toSummary(findStay(id));
    }

    @Transactional
    public StaySummaryDto createStay(StayRequest request) {
        Room room = findRoom(request.roomId());
        Guest guest = guestRepository.save(newGuest(request.guestName(), request.guestPhone()));
        Stay stay = new Stay();
        applyStayRequest(stay, guest, room, request);
        return toSummary(stayRepository.save(stay));
    }

    @Transactional
    public StaySummaryDto updateStay(Long id, StayRequest request) {
        Stay stay = findStay(id);
        Guest guest = stay.getGuest();
        guest.setName(request.guestName());
        guest.setPhone(request.guestPhone());
        guestRepository.save(guest);
        Room room = findRoom(request.roomId());
        applyStayRequest(stay, guest, room, request);
        return toSummary(stayRepository.save(stay));
    }

    @Transactional
    public void deleteStay(Long id) {
        Stay stay = findStay(id);
        depositRepository.findByStayIdOrderByTransactionDateAscIdAsc(id).forEach(depositRepository::delete);
        monthlyRecordRepository.findByStayIdOrderByYearDescBillingMonthDescChargeTypeAsc(id).forEach(monthlyRecordRepository::delete);
        stayRepository.delete(stay);
    }

    public List<DepositTransaction> listDeposits(Long stayId) {
        findStay(stayId);
        return depositRepository.findByStayIdOrderByTransactionDateAscIdAsc(stayId);
    }

    @Transactional
    public DepositTransaction addDeposit(Long stayId, DepositTransactionRequest request) {
        Stay stay = findStay(stayId);
        DepositTransaction tx = new DepositTransaction();
        tx.setStay(stay);
        tx.setType(request.type());
        tx.setAmount(request.amount());
        tx.setTransactionDate(request.transactionDate());
        tx.setNotes(request.notes());
        return depositRepository.save(tx);
    }

    @Transactional
    public void deleteDeposit(Long stayId, Long txId) {
        DepositTransaction tx = depositRepository.findById(txId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        if (!tx.getStay().getId().equals(stayId)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }
        depositRepository.delete(tx);
    }

    public List<MonthlyRecord> listMonthlyRecords(Long stayId) {
        findStay(stayId);
        return monthlyRecordRepository.findByStayIdOrderByYearDescBillingMonthDescChargeTypeAsc(stayId);
    }

    @Transactional
    public MonthlyRecord upsertMonthlyRecord(MonthlyRecordRequest request) {
        Stay stay = findStay(request.stayId());
        MonthlyRecord record = monthlyRecordRepository
                .findByStayIdAndYearAndBillingMonthAndChargeType(
                        request.stayId(), request.year(), request.month(), request.chargeType())
                .orElseGet(() -> {
                    MonthlyRecord created = new MonthlyRecord();
                    created.setStay(stay);
                    created.setYear(request.year());
                    created.setBillingMonth(request.month());
                    created.setChargeType(request.chargeType());
                    return created;
                });
        record.setExpectedAmount(request.expectedAmount());
        record.setPaid(request.paid());
        record.setPaymentDate(request.paymentDate());
        record.setPaymentNotes(request.paymentNotes());
        record.setSubMeterUnits(request.subMeterUnits());
        record.setMeterReadingNotes(request.meterReadingNotes());
        record.setCombinedWithNote(request.combinedWithNote());
        return monthlyRecordRepository.save(record);
    }

    public RentMatrixDto buildMatrix(int fromYear, int fromMonth, int toYear, int toMonth) {
        List<Stay> stays = stayRepository.findAllByOrderByRoom_SortOrderAscStartDateDesc();
        List<StaySummaryDto> columns = stays.stream().map(this::toSummary).toList();

        List<MatrixRowDto> rows = new ArrayList<>();
        Map<String, Map<Long, MatrixCellDto>> cells = new LinkedHashMap<>();

        YearMonth cursor = YearMonth.of(fromYear, fromMonth);
        YearMonth end = YearMonth.of(toYear, toMonth);
        while (!cursor.isAfter(end)) {
            int y = cursor.getYear();
            int m = cursor.getMonthValue();
            String monthLabel = cursor.getMonth().getDisplayName(TextStyle.SHORT, Locale.ENGLISH) + " " + y;
            rows.add(new MatrixRowDto(y + "-" + m + "-RENT", monthLabel + " - Rent", ChargeType.RENT, y, m));
            rows.add(new MatrixRowDto(y + "-" + m + "-ELEC", monthLabel + " - Elec bill", ChargeType.ELECTRICITY, y, m));
            cursor = cursor.plusMonths(1);
        }

        for (Stay stay : stays) {
            List<MonthlyRecord> records = monthlyRecordRepository.findByStayIdOrderByYearDescBillingMonthDescChargeTypeAsc(stay.getId());
            for (MonthlyRecord record : records) {
                String key = record.getYear() + "-" + record.getBillingMonth() + "-" +
                        (record.getChargeType() == ChargeType.RENT ? "RENT" : "ELEC");
                cells.computeIfAbsent(key, k -> new LinkedHashMap<>())
                        .put(stay.getId(), toCell(record));
            }
        }

        return new RentMatrixDto(columns, rows, cells);
    }

    public List<RoomContact> listContacts() {
        return roomContactRepository.findAllByOrderByRoom_SortOrderAscNameAsc();
    }

    public List<CancelledAgreement> listCancelled() {
        return cancelledAgreementRepository.findAllByOrderByCancelledDateDescGuestNameAsc();
    }

    public DepositSummaryDto depositSummary(Long stayId) {
        return computeDeposit(findStay(stayId));
    }

    private MatrixCellDto toCell(MonthlyRecord record) {
        String display = record.getPaymentNotes();
        if (display == null || display.isBlank()) {
            if (record.getExpectedAmount() != null) {
                display = record.getExpectedAmount().toPlainString();
            } else {
                display = record.isPaid() ? "Paid" : "Pending";
            }
        }
        if (record.getSubMeterUnits() != null) {
            display = "Sub meter - " + record.getSubMeterUnits() + " units\n" + display;
        }
        if (record.getMeterReadingNotes() != null && !record.getMeterReadingNotes().isBlank()) {
            display = record.getMeterReadingNotes() + "\n" + display;
        }
        if (record.getCombinedWithNote() != null && !record.getCombinedWithNote().isBlank()) {
            display = record.getCombinedWithNote() + "\n" + display;
        }
        return new MatrixCellDto(
                record.getStay().getId(),
                record.getId(),
                record.isPaid(),
                effectivePaymentDate(record),
                record.getExpectedAmount(),
                display,
                record.getSubMeterUnits()
        );
    }

    private StaySummaryDto toSummary(Stay stay) {
        YearMonth now = YearMonth.now();
        YearMonth dueRentPeriod = now.minusMonths(1);
        MonthlyStatusDto rent = monthlyStatus(stay.getId(), dueRentPeriod.getYear(), dueRentPeriod.getMonthValue(), ChargeType.RENT);
        MonthlyStatusDto elec = monthlyStatus(stay.getId(), now.getYear(), now.getMonthValue(), ChargeType.ELECTRICITY);
        return new StaySummaryDto(
                stay.getId(),
                stay.getGuest().getId(),
                stay.getGuest().getName(),
                stay.getGuest().getPhone(),
                stay.getRoom().getId(),
                stay.getRoom().getName(),
                stay.getStartDate(),
                stay.getEndDate(),
                stay.getStatus(),
                stay.getAgreementDeposit(),
                stay.getAgreementRent(),
                stay.getComments(),
                computeDeposit(stay),
                rent,
                elec
        );
    }

    private LocalDate effectivePaymentDate(MonthlyRecord record) {
        if (record.getPaymentDate() != null) {
            return record.getPaymentDate();
        }
        if (record.getPaymentNotes() == null) {
            return null;
        }
        java.util.regex.Matcher matcher = java.util.regex.Pattern
                .compile("(\\d{1,2})[/-](\\d{1,2})[/-](\\d{4})")
                .matcher(record.getPaymentNotes());
        if (!matcher.find()) {
            return null;
        }
        try {
            return LocalDate.of(
                    Integer.parseInt(matcher.group(3)),
                    Integer.parseInt(matcher.group(2)),
                    Integer.parseInt(matcher.group(1)));
        } catch (RuntimeException ignored) {
            return null;
        }
    }

    private MonthlyStatusDto monthlyStatus(Long stayId, int year, int month, ChargeType type) {
        return monthlyRecordRepository.findByStayIdAndYearAndBillingMonthAndChargeType(stayId, year, month, type)
                .map(r -> new MonthlyStatusDto(
                        r.getId(), r.getYear(), r.getBillingMonth(), r.getChargeType(),
                        r.getExpectedAmount(), r.isPaid(), effectivePaymentDate(r), r.getPaymentNotes(),
                        r.getSubMeterUnits(), r.getMeterReadingNotes(), r.getCombinedWithNote()))
                .orElse(null);
    }

    private DepositSummaryDto computeDeposit(Stay stay) {
        List<DepositTransaction> txs = depositRepository.findByStayIdOrderByTransactionDateAscIdAsc(stay.getId());
        BigDecimal paid = sumByType(txs, DepositTransactionType.PAYMENT);
        BigDecimal returned = sumByType(txs, DepositTransactionType.RETURN);
        BigDecimal deducted = sumByType(txs, DepositTransactionType.DEDUCTION);
        BigDecimal agreement = stay.getAgreementDeposit() != null ? stay.getAgreementDeposit() : BigDecimal.ZERO;
        BigDecimal pending = agreement.subtract(paid).max(BigDecimal.ZERO);
        boolean fullyPaid = paid.compareTo(agreement) >= 0;
        boolean fullySettled = fullyPaid && returned.add(deducted).compareTo(agreement) >= 0;
        return new DepositSummaryDto(agreement, paid, returned, deducted, pending, fullyPaid, fullySettled);
    }

    private BigDecimal sumByType(List<DepositTransaction> txs, DepositTransactionType type) {
        return txs.stream()
                .filter(t -> t.getType() == type)
                .map(DepositTransaction::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private void applyStayRequest(Stay stay, Guest guest, Room room, StayRequest request) {
        stay.setGuest(guest);
        stay.setRoom(room);
        stay.setStartDate(request.startDate());
        stay.setEndDate(request.endDate());
        stay.setStatus(request.status());
        stay.setAgreementDeposit(request.agreementDeposit());
        stay.setAgreementRent(request.agreementRent());
        stay.setComments(request.comments());
        stay.setElectricityMeterV1(request.electricityMeterV1());
        stay.setElectricityMeterV2(request.electricityMeterV2());
    }

    private Guest newGuest(String name, String phone) {
        Guest guest = new Guest();
        guest.setName(name);
        guest.setPhone(phone);
        return guest;
    }

    private Stay findStay(Long id) {
        return stayRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Stay not found"));
    }

    private Room findRoom(Long id) {
        return roomRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Room not found"));
    }
}
