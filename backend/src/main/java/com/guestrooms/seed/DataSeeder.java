package com.guestrooms.seed;

import com.guestrooms.model.*;
import com.guestrooms.repository.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;

@Component
public class DataSeeder {

    @Value("${app.seed-on-startup:true}")
    private boolean seedOnStartup;

    private final RoomRepository roomRepository;
    private final GuestRepository guestRepository;
    private final StayRepository stayRepository;
    private final DepositTransactionRepository depositRepository;
    private final MonthlyRecordRepository monthlyRepository;
    private final RoomContactRepository contactRepository;
    private final CancelledAgreementRepository cancelledRepository;

    public DataSeeder(
            RoomRepository roomRepository,
            GuestRepository guestRepository,
            StayRepository stayRepository,
            DepositTransactionRepository depositRepository,
            MonthlyRecordRepository monthlyRepository,
            RoomContactRepository contactRepository,
            CancelledAgreementRepository cancelledRepository) {
        this.roomRepository = roomRepository;
        this.guestRepository = guestRepository;
        this.stayRepository = stayRepository;
        this.depositRepository = depositRepository;
        this.monthlyRepository = monthlyRepository;
        this.contactRepository = contactRepository;
        this.cancelledRepository = cancelledRepository;
    }

    @EventListener(ApplicationReadyEvent.class)
    @Order(100)
    @Transactional
    public void seedOnStartup() {
        if (!seedOnStartup || roomRepository.count() > 0) {
            return;
        }
        seedRooms();
        seedContacts();
        seedActiveStays();
        seedLeftStays();
        seedCancelled();
    }

    private void seedRooms() {
        createRoom("Room 1", 1, "33019572", "920425", null);
        createRoom("Room 2", 2, "33306849", "920584", null);
        createRoom("Room 3", 3, "31902231", "919373", null);
        createRoom("Room 4", 4, null, null, null);
        createRoom("Room 5", 5, "31902240", null, null);
        createRoom("Room 6", 6, "31902231", null, null);
        createRoom("Room A", 7, "33351887", null, null);
        createRoom("Room B", 8, "33351887", null, null);
    }

    private Room createRoom(String name, int order, String mainMeter, String subMeter, String account) {
        Room room = new Room();
        room.setName(name);
        room.setSortOrder(order);
        room.setMainMeterId(mainMeter);
        room.setSubMeterId(subMeter);
        room.setElectricityAccount(account);
        return roomRepository.save(room);
    }

    private Room room(String name) {
        return roomRepository.findByNameIgnoreCase(name).orElseThrow();
    }

    private void seedContacts() {
        addContact("Room 1", "Laxman Mourya", "9969860152", true);
        addContact("Room 1", "Sunil Mourya", "8433614594", false);
        addContact("Room 1", "Aachal Mourya", "9967046385", false);
        addContact("Room 1", "Shivkumari Mourya", "9987461070", false);
        addContact("Room 1", "Anil Mourya", "8433692036", false);
        addContact("Room 2", "Suyog", "9869201788", true);
        addContact("Room 3", "Sunny Rana", "9004108437", false);
        addContact("Room 3", "Dharmendra", "8425083426 / 9987244550", true);
        addContact("Room 4", "Nitin", "8097171861", true);
        addContact("Room 5", "Devilal", "8355907610", true);
        addContact("Room 6", "Rajesh Varma", "7304307018", true);
        addContact("Room 6", "Anshika Varma", "8591544176", false);
    }

    private void addContact(String roomName, String name, String phone, boolean primary) {
        RoomContact c = new RoomContact();
        c.setRoom(room(roomName));
        c.setName(name);
        c.setPhone(phone);
        c.setPrimaryContact(primary);
        contactRepository.save(c);
    }

    private void seedActiveStays() {
        Stay r1 = createStay("Laxman Maurya", "9969860152", "Room 1",
                LocalDate.of(2025, 11, 1), null, StayStatus.ACTIVE,
                bd("50000"), bd("8000"), null, "33019572", null);
        deposit(r1, DepositTransactionType.PAYMENT, bd("2000"), LocalDate.of(2025, 10, 18), "2k - 18/10/2025");
        deposit(r1, DepositTransactionType.PAYMENT, bd("48000"), LocalDate.of(2025, 10, 28), "48k - 28/10/2025");

        Stay r2 = createStay("Suyog", "9869201788", "Room 2",
                LocalDate.of(2025, 10, 10), null, StayStatus.ACTIVE,
                bd("50000"), bd("8000"), null, "33306849", null);
        deposit(r2, DepositTransactionType.PAYMENT, bd("2000"), LocalDate.of(2025, 10, 7), "2k - 7/10/2025");
        deposit(r2, DepositTransactionType.PAYMENT, bd("28000"), LocalDate.of(2025, 10, 9), "28k - 9/10/2025");
        deposit(r2, DepositTransactionType.PAYMENT, bd("10000"), LocalDate.of(2025, 10, 13), "10k - 13/10/2025");
        deposit(r2, DepositTransactionType.PAYMENT, bd("10000"), LocalDate.of(2025, 12, 11), "10k - 11/12/2025");

        Stay r3 = createStay("Dharmendra", "8425083426", "Room 3",
                LocalDate.of(2025, 11, 1), null, StayStatus.ACTIVE,
                bd("50000"), bd("8000"), "Changed from Room 4 to Room 3 on 19/1/2026", "31902231", null);
        deposit(r3, DepositTransactionType.PAYMENT, bd("4000"), LocalDate.of(2025, 10, 30), "4k - 30/10/2025");
        deposit(r3, DepositTransactionType.PAYMENT, bd("21000"), LocalDate.of(2025, 11, 5), "21k - 5/11/2025");
        deposit(r3, DepositTransactionType.PAYMENT, bd("10000"), LocalDate.of(2026, 1, 8), "10k - 8/1/2026");
        deposit(r3, DepositTransactionType.PAYMENT, bd("15000"), LocalDate.of(2026, 2, 1), "15k - 1/2/2026");

        Stay r4 = createStay("Nitin", "8097171861", "Room 4",
                LocalDate.of(2026, 1, 19), null, StayStatus.ACTIVE,
                bd("50000"), bd("8500"), null, null, null);
        deposit(r4, DepositTransactionType.PAYMENT, bd("5000"), LocalDate.of(2026, 1, 9), "5k - 9/1/2026");
        deposit(r4, DepositTransactionType.PAYMENT, bd("45000"), LocalDate.of(2026, 1, 26), "45k - 26/1/2026");

        Stay r5 = createStay("Devilal", "8355907610", "Room 5",
                LocalDate.of(2025, 10, 5), null, StayStatus.ACTIVE,
                bd("50000"), bd("8000"), null, "31902240", null);
        deposit(r5, DepositTransactionType.PAYMENT, bd("1100"), LocalDate.of(2025, 9, 22), "1.1k - 22/9/2025");
        deposit(r5, DepositTransactionType.PAYMENT, bd("23900"), LocalDate.of(2025, 10, 5), "23.9k - 5/10/2025");
        deposit(r5, DepositTransactionType.PAYMENT, bd("25000"), LocalDate.of(2025, 11, 8), "25k - 8/11/2025");

        Stay r6 = createStay("Rajesh Verma", "7304307018", "Room 6",
                LocalDate.of(2025, 10, 1), null, StayStatus.ACTIVE,
                bd("50000"), bd("9000"), null, "31902231", null);
        deposit(r6, DepositTransactionType.PAYMENT, bd("15000"), LocalDate.of(2025, 9, 19), "15k - 19/9/2025");
        deposit(r6, DepositTransactionType.PAYMENT, bd("20000"), LocalDate.of(2025, 9, 29), "20k - 29/9/2025");
        deposit(r6, DepositTransactionType.PAYMENT, bd("15000"), LocalDate.of(2025, 10, 1), "15k - 1/10/2025");

        seedMonthlySamples(r1, r2, r3, r4, r5, r6);
    }

    private void seedLeftStays() {
        Stay surveA = createStay("Surve aunty", null, "Room A",
                LocalDate.of(2025, 1, 1), LocalDate.of(2026, 6, 15), StayStatus.LEFT,
                bd("30000"), bd("7000"), "Left on May 2026", null, null);
        deposit(surveA, DepositTransactionType.PAYMENT, bd("50000"), null, "50k deposit paid");
        deposit(surveA, DepositTransactionType.RETURN, bd("10000"), LocalDate.of(2026, 5, 8), "10k returned 8/5/2026");
        deposit(surveA, DepositTransactionType.RETURN, bd("10000"), LocalDate.of(2026, 5, 9), "10k returned 9/5/2026");
        deposit(surveA, DepositTransactionType.RETURN, bd("20000"), LocalDate.of(2026, 5, 17), "20k returned 17/5/2026");
        deposit(surveA, DepositTransactionType.DEDUCTION, bd("4500"), LocalDate.of(2026, 5, 26),
                "15 days rent of 2 rooms 4500 deducted from deposit");

        createStay("Ritesh Surve", null, "Room B",
                LocalDate.of(2025, 1, 1), LocalDate.of(2026, 6, 15), StayStatus.LEFT,
                bd("30000"), bd("7000"), "Left on May 2026", null, null);

        Stay rajeshOld = createStay("Rajesh Verma (Room 3)", "7304307018", "Room 3",
                LocalDate.of(2025, 11, 1), LocalDate.of(2026, 1, 19), StayStatus.LEFT,
                bd("50000"), bd("8000"), null, null, null);
        deposit(rajeshOld, DepositTransactionType.PAYMENT, bd("5000"), LocalDate.of(2025, 10, 27), "5k - 27/10/2025");
        deposit(rajeshOld, DepositTransactionType.PAYMENT, bd("45000"), LocalDate.of(2025, 11, 25), "45k - 25/11/2025");
        deposit(rajeshOld, DepositTransactionType.RETURN, bd("50000"), LocalDate.of(2026, 2, 1), "50k paid on 1/2/2026 (deposit return)");
    }

    private void seedCancelled() {
        addCancelled("Vikram", "Room 1", bd("40000"), bd("8000"),
                "Deposit - 40k, Rent - 8k", "Cancelled agreement");
        addCancelled("Jyoti", "Room 3", bd("50000"), bd("7500"),
                "2k paid - 16-10-2025", "Token returned fully");
        addCancelled("Prakash", "Room 4", bd("50000"), bd("7500"),
                "5k paid - 30-9-2025", null);
        addCancelled("Aparna", "Room 4", bd("50000"), bd("8000"),
                "2k paid - 14-10-2025, 3k paid - 15-10-2025",
                "30k paid - 28/10/2025, 29k refunded - 1/11/2025");
    }

    private void addCancelled(String guest, String roomName, BigDecimal dep, BigDecimal rent, String history, String refund) {
        CancelledAgreement c = new CancelledAgreement();
        c.setGuestName(guest);
        c.setRoom(room(roomName));
        c.setAgreementDeposit(dep);
        c.setAgreementRent(rent);
        c.setDepositHistory(history);
        c.setRefundNotes(refund);
        c.setCancelledDate(LocalDate.of(2025, 11, 1));
        cancelledRepository.save(c);
    }

    private void seedMonthlySamples(Stay... stays) {
        // Room 1 - Laxman sample months
        monthly(stays[0], 2025, 11, ChargeType.RENT, bd("8000"), true, "8k paid on 7/12/2025", null, null, null);
        monthly(stays[0], 2025, 11, ChargeType.ELECTRICITY, bd("450"), true, "450 paid on 17/12/2025", null, null, null);
        monthly(stays[0], 2026, 1, ChargeType.ELECTRICITY, bd("450"), true, "450 paid on 15/2/2026", 18,
                "26/1/2026\n19729 - 19667 = 62 units", null);
        monthly(stays[0], 2026, 4, ChargeType.ELECTRICITY, bd("1200"), true, "1200 paid on 24/5/2026", 939,
                "Sub meter - 939 units (Current reading 2379)", null);
        monthly(stays[0], 2026, 5, ChargeType.RENT, bd("8000"), false, "8k", null, null, null);

        monthly(stays[1], 2025, 10, ChargeType.RENT, bd("5420"), true, "5420 paid on 1/11/2025 (21 days)", null, null, null);
        monthly(stays[2], 2026, 3, ChargeType.ELECTRICITY, bd("819"), true, "819 paid on 13/4/2026", 93,
                "Sub meter - 93 units", null);
        monthly(stays[5], 2025, 11, ChargeType.ELECTRICITY, null, true, "Combined with Room 6",
                null, null, "Combined with Room 6");
    }

    private Stay createStay(String guestName, String phone, String roomName,
                            LocalDate start, LocalDate end, StayStatus status,
                            BigDecimal deposit, BigDecimal rent, String comments,
                            String meterV1, String meterV2) {
        Guest guest = new Guest();
        guest.setName(guestName);
        guest.setPhone(phone);
        guest = guestRepository.save(guest);

        Stay stay = new Stay();
        stay.setGuest(guest);
        stay.setRoom(room(roomName));
        stay.setStartDate(start);
        stay.setEndDate(end);
        stay.setStatus(status);
        stay.setAgreementDeposit(deposit);
        stay.setAgreementRent(rent);
        stay.setComments(comments);
        stay.setElectricityMeterV1(meterV1);
        stay.setElectricityMeterV2(meterV2);
        return stayRepository.save(stay);
    }

    private void deposit(Stay stay, DepositTransactionType type, BigDecimal amount, LocalDate date, String notes) {
        DepositTransaction tx = new DepositTransaction();
        tx.setStay(stay);
        tx.setType(type);
        tx.setAmount(amount);
        tx.setTransactionDate(date);
        tx.setNotes(notes);
        depositRepository.save(tx);
    }

    private void monthly(Stay stay, int year, int month, ChargeType type, BigDecimal expected,
                         boolean paid, String notes, Integer units, String meterNotes, String combined) {
        MonthlyRecord r = new MonthlyRecord();
        r.setStay(stay);
        r.setYear(year);
        r.setBillingMonth(month);
        r.setChargeType(type);
        r.setExpectedAmount(expected);
        r.setPaid(paid);
        r.setPaymentDate(parsePaymentDate(notes));
        r.setPaymentNotes(notes);
        r.setSubMeterUnits(units);
        r.setMeterReadingNotes(meterNotes);
        r.setCombinedWithNote(combined);
        monthlyRepository.save(r);
    }

    private LocalDate parsePaymentDate(String notes) {
        if (notes == null) return null;
        java.util.regex.Matcher matcher = java.util.regex.Pattern
                .compile("(\\d{1,2})[/-](\\d{1,2})[/-](\\d{4})")
                .matcher(notes);
        if (!matcher.find()) return null;
        try {
            return LocalDate.of(
                    Integer.parseInt(matcher.group(3)),
                    Integer.parseInt(matcher.group(2)),
                    Integer.parseInt(matcher.group(1)));
        } catch (RuntimeException ignored) {
            return null;
        }
    }

    private static BigDecimal bd(String value) {
        return new BigDecimal(value);
    }
}
