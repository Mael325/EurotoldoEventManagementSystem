package ec.edu.espe.eurotoldo.controller;

import ec.edu.espe.eurotoldo.model.Assignment;
import ec.edu.espe.eurotoldo.model.Category;
import ec.edu.espe.eurotoldo.model.Customer;
import ec.edu.espe.eurotoldo.model.Equipment;
import ec.edu.espe.eurotoldo.model.Event;
import ec.edu.espe.eurotoldo.model.Payment;
import ec.edu.espe.eurotoldo.model.Quote;
import ec.edu.espe.eurotoldo.model.Reservation;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class ReservationPaymentTest {
    private final LocalDate day = LocalDate.of(2027, 2, 6);
    private final Customer customer = new Customer(1, "Ana", "0991234567", "ana@example.org", "Quito");
    private final Equipment chairs = new Equipment(1, "Silla", new Category(1, "Sillas", "Madera"), 4.50, 10);
    private final Map<Integer, Quote> quotes = new HashMap<>();
    private final Map<Integer, Reservation> savedReservations = new HashMap<>();
    private final Map<Integer, Payment> savedPayments = new HashMap<>();
    private ReservationController reservations;
    private PaymentController payments;

    @BeforeEach
    void setUp() {
        EquipmentController equipment = new EquipmentController();
        equipment.getEquipmentList().add(chairs);
        QuoteController catalog = new QuoteController(new CustomerController(), new EventController(), equipment) {
            @Override
            public Quote findQuoteById(int id) {
                return quotes.get(id);
            }
        };
        reservations = new ReservationController(catalog, equipment, new ReservationApiClient() {
            @Override
            public boolean addReservation(Reservation reservation) {
                return savedReservations.putIfAbsent(reservation.getId(), reservation) == null;
            }

            @Override
            public boolean cancelReservation(int id) {
                return savedReservations.containsKey(id);
            }

            @Override
            public boolean completeReservation(int id) {
                return savedReservations.containsKey(id);
            }
        });
        payments = new PaymentController(reservations, new PaymentApiClient() {
            @Override
            public boolean addPayment(Payment payment) {
                return savedPayments.putIfAbsent(payment.getId(), payment) == null;
            }
        });
    }

    private Quote quote(int id, int startOffset, int endOffset, int quantity) {
        Event event = new Event(id, "Feria", "Quito", day.plusDays(startOffset), day.plusDays(endOffset));
        Quote quote = new Quote(id, customer, event);
        assertTrue(quote.addAssignment(new Assignment(id, chairs, quantity)));
        quotes.put(id, quote);
        return quote;
    }

    @Test
    void requiresApprovalAndRejectsDuplicateReservations() {
        Quote quote = quote(1, 0, 1, 4);
        assertFalse(reservations.createReservationFromQuote(1));
        assertTrue(savedReservations.isEmpty());
        assertTrue(quote.approve());
        assertTrue(reservations.createReservationFromQuote(1));
        assertEquals(36.0, savedReservations.get(1).getTotalAmount());
        assertFalse(reservations.createReservationFromQuote(1));
        assertEquals(1, reservations.getReservations().size());
    }

    @Test
    void includesLastDayAndReleasesStockAfterCancellationOrCompletion() {
        quote(1, 0, 1, 7).approve();
        quote(2, 1, 2, 4).approve();
        assertTrue(reservations.createReservationFromQuote(1));
        var check = reservations.checkReservation(2);
        assertEquals(3, check.items().get(0).available());
        assertFalse(check.allowed());
        assertFalse(reservations.createReservationFromQuote(2));
        assertTrue(reservations.cancelReservation(1));
        assertFalse(reservations.completeReservation(1));
        assertTrue(reservations.createReservationFromQuote(2));
        assertTrue(reservations.completeReservation(2));
        assertFalse(reservations.cancelReservation(2));
        assertTrue(reservations.isEquipmentAvailableForEvent(1, 10, quotes.get(2).getEvent()));
    }

    @Test
    void countsOnlySimultaneousBookingsAcrossTheRequestedDates() {
        quote(1, 0, 0, 7).approve();
        quote(2, 1, 1, 6).approve();
        quote(3, 0, 1, 3).approve();
        assertTrue(reservations.createReservationFromQuote(1));
        assertTrue(reservations.createReservationFromQuote(2));
        assertEquals(3, reservations.checkReservation(3).items().get(0).available());
        assertTrue(reservations.createReservationFromQuote(3));
        assertFalse(reservations.isEquipmentAvailableForEvent(1, 1, quotes.get(1).getEvent()));
        assertTrue(reservations.isEquipmentAvailableForEvent(1, 1, quotes.get(2).getEvent()));
    }

    @Test
    void rechecksStockBeforeSavingAndGroupsRepeatedEquipment() {
        Quote quote = quote(1, 0, 0, 6);
        quote.approve();
        assertTrue(reservations.checkReservation(1).allowed());
        chairs.setAvailableQuantity(5);
        assertFalse(reservations.createReservationFromQuote(1));
        chairs.setAvailableQuantity(10);
        quote.getAssignments().add(new Assignment(2, chairs, 5));
        assertEquals(11, reservations.checkReservation(1).items().get(0).requested());
        assertFalse(reservations.createReservationFromQuote(1));
        assertTrue(savedReservations.isEmpty());
    }

    @Test
    void partialCashPaymentAndBankTransferSettleTheBalance() {
        quote(1, 0, 1, 4).approve();
        assertTrue(reservations.createReservationFromQuote(1));
        assertTrue(payments.addCashPayment(1, 1, 10.25, "Ana"));
        assertEquals(25.75, payments.calculateBalance(1));
        assertFalse(payments.addCashPayment(1, 1, 1, "Ana"));
        assertFalse(payments.addCashPayment(2, 1, 25.76, "Ana"));
        assertTrue(payments.addTransferPayment(2, 1, 25.75, "Banco", "DEMO-2"));
        assertEquals(36, payments.calculatePaidAmount(1));
        assertEquals(0, payments.calculateBalance(1));
        assertFalse(payments.addCashPayment(3, 1, 0.01, "Ana"));
        assertEquals(2, savedPayments.size());
    }

    @Test
    void rejectsInvalidAmountsAndPaymentsOnCancelledOrMissingReservations() {
        assertFalse(payments.addCashPayment(1, 1, 1, "Ana"));
        quote(1, 0, 0, 2).approve();
        assertTrue(reservations.createReservationFromQuote(1));
        for (double amount : new double[]{0, -1, Double.NaN, Double.POSITIVE_INFINITY, 0.001}) {
            assertFalse(payments.addCashPayment(1, 1, amount, "Ana"));
        }
        assertTrue(reservations.cancelReservation(1));
        assertFalse(payments.addTransferPayment(1, 1, 5, "Banco", "DEMO-1"));
        assertTrue(savedPayments.isEmpty());
    }
}
