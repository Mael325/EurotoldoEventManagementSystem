package ec.edu.espe.eurotoldo.controller;

import ec.edu.espe.eurotoldo.model.Assignment;
import ec.edu.espe.eurotoldo.model.Equipment;
import ec.edu.espe.eurotoldo.model.Event;
import ec.edu.espe.eurotoldo.model.Quote;
import ec.edu.espe.eurotoldo.model.Reservation;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/**
 *
 * @author Juan Alvarez, Anthony Arévalo,
 * Dylan Cumbajin, MosQ, @ESPE
 */
public class ReservationController {

    private final ArrayList<Reservation> reservations;
    private final ReservationApiClient apiClient;

    private final QuoteController quoteController;
    private final EquipmentController equipmentController;

    public ReservationController(
            QuoteController quoteController,
            EquipmentController equipmentController) {

        this(quoteController, equipmentController, new ReservationApiClient());
    }

    ReservationController(QuoteController quoteController, EquipmentController equipmentController,
            ReservationApiClient apiClient) {
        reservations = new ArrayList<>();
        this.apiClient = apiClient;
        this.quoteController = quoteController;
        this.equipmentController = equipmentController;
    }

    public boolean loadReservations() {

        ArrayList<Reservation> loadedReservations
                = apiClient.getReservations();

        if (loadedReservations == null) {
            return false;
        }

        reservations.clear();

        for (Reservation reservation
                : loadedReservations) {

            if (!isValid(reservation)
                    || findReservationById(
                            reservation.getId()) != null) {

                reservations.clear();
                return false;
            }

            reservations.add(reservation);
        }

        return true;
    }

    public enum ReservationIssue {
        ALREADY_RESERVED, MISSING_QUOTE, NOT_APPROVED, EMPTY_QUOTE, INVALID_QUOTE, INSUFFICIENT_STOCK
    }

    public record Availability(String name, long requested, int available) {
        public boolean sufficient() {
            return requested > 0 && requested <= available;
        }
    }

    public record ReservationCheck(Quote quote, List<Availability> items, ReservationIssue issue) {
        public boolean allowed() {
            return issue == null;
        }
    }

    public ReservationCheck checkReservation(int quoteId) {
        if (findReservationById(quoteId) != null) {
            return new ReservationCheck(null, List.of(), ReservationIssue.ALREADY_RESERVED);
        }
        Quote quote = quoteId > 0 ? quoteController.findQuoteById(quoteId) : null;
        if (quote == null) {
            return new ReservationCheck(null, List.of(), ReservationIssue.MISSING_QUOTE);
        }
        if (!quote.isApproved()) {
            return new ReservationCheck(quote, List.of(), ReservationIssue.NOT_APPROVED);
        }
        if (quote.getAssignments() == null || quote.getAssignments().isEmpty()) {
            return new ReservationCheck(quote, List.of(), ReservationIssue.EMPTY_QUOTE);
        }
        if (quote.getEvent() == null || !quote.getEvent().hasValidDates() || quote.getCustomer() == null) {
            return new ReservationCheck(quote, List.of(), ReservationIssue.INVALID_QUOTE);
        }

        Map<Integer, Long> requested = new LinkedHashMap<>();
        for (Assignment line : quote.getAssignments()) {
            if (line == null || line.getEquipment() == null || line.getQuantity() <= 0) {
                return new ReservationCheck(quote, List.of(), ReservationIssue.INVALID_QUOTE);
            }
            requested.merge(line.getEquipment().getId(), (long) line.getQuantity(), Long::sum);
        }
        double total = quote.calculateTotal();
        if (!Double.isFinite(total) || total <= 0) {
            return new ReservationCheck(quote, List.of(), ReservationIssue.INVALID_QUOTE);
        }

        List<Availability> items = new ArrayList<>();
        for (var entry : requested.entrySet()) {
            int id = entry.getKey();
            String name = quote.findAssignmentByEquipmentId(id).getEquipment().getName();
            items.add(new Availability(name, entry.getValue(), availableForEvent(id, quote.getEvent())));
        }
        boolean enough = items.stream().allMatch(Availability::sufficient);
        return new ReservationCheck(quote, List.copyOf(items),
                enough ? null : ReservationIssue.INSUFFICIENT_STOCK);
    }

    public boolean createReservationFromQuote(int quoteId) {
        ReservationCheck check = checkReservation(quoteId);
        if (!check.allowed()) {
            return false;
        }
        Quote quote = check.quote();

        try {
            Reservation reservation = new Reservation(
                    quoteId,
                    quote
            );

            if (!apiClient.addReservation(reservation)) {
                return false;
            }

            reservations.add(reservation);
            return true;

        } catch (IllegalArgumentException exception) {
            return false;
        }
    }

    public Reservation findReservationById(int id) {

        for (Reservation reservation : reservations) {

            if (reservation.getId() == id) {
                return reservation;
            }
        }

        return null;
    }

    public boolean isEquipmentAvailableForEvent(int equipmentId, int requestedQuantity, Event event) {
        return requestedQuantity > 0 && requestedQuantity <= availableForEvent(equipmentId, event);
    }

    private int availableForEvent(int equipmentId, Event event) {
        Equipment equipment = equipmentController.findEquipmentById(equipmentId);
        if (equipment == null || event == null || !event.hasValidDates()) {
            return 0;
        }
        return Math.max(0, equipment.getAvailableQuantity() - getReservedQuantity(equipmentId, event));
    }

    /** Peak simultaneous demand during the requested interval, including both rental dates. */
    public int getReservedQuantity(int equipmentId, Event requestedEvent) {
        if (requestedEvent == null || !requestedEvent.hasValidDates()) {
            return 0;
        }
        Map<Long, Long> changes = new TreeMap<>();
        for (Reservation reservation : reservations) {
            Event event = reservation.getEvent();
            if (Reservation.CANCELLED.equals(reservation.getStatus())
                    || Reservation.COMPLETED.equals(reservation.getStatus())
                    || !datesOverlap(event, requestedEvent)) {
                continue;
            }
            for (Assignment line : reservation.getAssignments()) {
                if (line.getEquipment().getId() == equipmentId) {
                    long quantity = line.getQuantity();
                    changes.merge(event.getStartDate().toEpochDay(), quantity, Long::sum);
                    changes.merge(event.getEndDate().toEpochDay() + 1, -quantity, Long::sum);
                }
            }
        }
        long active = 0;
        long peak = 0;
        for (long change : changes.values()) {
            active += change;
            peak = Math.max(peak, active);
        }
        return (int) Math.min(peak, Integer.MAX_VALUE);
    }

    public boolean cancelReservation(int id) {

        Reservation reservation
                = findReservationById(id);

        if (reservation == null
                || Reservation.CANCELLED.equals(
                        reservation.getStatus())
                || Reservation.COMPLETED.equals(
                        reservation.getStatus())) {

            return false;
        }

        if (!apiClient.cancelReservation(id)) {
            return false;
        }

        return reservation.cancel();
    }

    public boolean completeReservation(int id) {

        Reservation reservation
                = findReservationById(id);

        if (reservation == null
                || !Reservation.CONFIRMED.equals(
                        reservation.getStatus())) {

            return false;
        }

        if (!apiClient.completeReservation(id)) {
            return false;
        }

        return reservation.complete();
    }

    public boolean removeReservation(int id) {

        Reservation reservation
                = findReservationById(id);

        if (reservation == null
                || !Reservation.CANCELLED.equals(
                        reservation.getStatus())) {

            return false;
        }

        if (!apiClient.deleteReservation(id)) {
            return false;
        }

        return reservations.remove(reservation);
    }

    public ArrayList<Reservation> getReservations() {
        return new ArrayList<>(reservations);
    }

    /*
     * Se conserva temporalmente para mantener compatibilidad
     * con las vistas anteriores. La API guarda cada cambio.
     */
    public boolean saveReservations() {
        return true;
    }

    private boolean datesOverlap(
            Event firstEvent,
            Event secondEvent) {

        if (firstEvent == null
                || secondEvent == null
                || !firstEvent.hasValidDates()
                || !secondEvent.hasValidDates()) {

            return false;
        }

        return !firstEvent.getEndDate().isBefore(
                secondEvent.getStartDate()
        ) && !secondEvent.getEndDate().isBefore(
                firstEvent.getStartDate()
        );
    }

    private boolean isValid(
            Reservation reservation) {

        if (reservation == null
                || reservation.getId() <= 0
                || reservation.getCustomer() == null
                || reservation.getEvent() == null
                || !reservation.getEvent().hasValidDates()
                || reservation.getReservationDate() == null
                || reservation.getAssignments() == null
                || reservation.getAssignments().isEmpty()
                || reservation.getTotalAmount() <= 0) {

            return false;
        }

        String status = reservation.getStatus();

        return Reservation.PENDING.equals(status)
                || Reservation.CONFIRMED.equals(status)
                || Reservation.CANCELLED.equals(status)
                || Reservation.COMPLETED.equals(status);
    }
}
