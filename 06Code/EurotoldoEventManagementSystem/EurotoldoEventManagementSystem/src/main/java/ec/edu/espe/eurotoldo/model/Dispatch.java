package ec.edu.espe.eurotoldo.model;

import java.time.LocalDate;
import lombok.Getter;
import lombok.ToString;

/**
 *
 * @author Alvarez Juan, Anthony Arévalo, Dylan Cumbajin, MosQ, @ESPE
 */
@Getter
@ToString
public class Dispatch {

    private int id;
    private Reservation reservation;
    private Equipment equipment;
    private int quantity;
    private LocalDate dispatchDate;
    private User responsibleUser;

    public Dispatch(int id,
            Reservation reservation,
            Equipment equipment,
            int quantity,
            LocalDate dispatchDate,
            User responsibleUser) {
        setId(id);
        setReservation(reservation);
        setEquipment(equipment);
        setQuantity(quantity);
        setDispatchDate(dispatchDate);
        setResponsibleUser(responsibleUser);
    }

    public void setId(int id) {
        if (id < 0) {
            throw new IllegalArgumentException("The ID cannot be negative.");
        }
        this.id = id;
    }

    public void setReservation(Reservation reservation) {
        if (reservation == null) {
            throw new IllegalArgumentException("A reservation is required.");
        }
        this.reservation = reservation;
    }

    public void setEquipment(Equipment equipment) {
        if (equipment == null || quantity > equipment.getTotalQuantity()) {
            throw new IllegalArgumentException("The equipment must have enough stock.");
        }
        this.equipment = equipment;
    }

    public void setQuantity(int quantity) {
        if (quantity <= 0 || quantity > equipment.getTotalQuantity()) {
            throw new IllegalArgumentException("Quantity must be positive and cannot exceed stock.");
        }
        this.quantity = quantity;
    }

    public void setDispatchDate(LocalDate dispatchDate) {
        if (dispatchDate == null) {
            throw new IllegalArgumentException("A dispatch date is required.");
        }
        this.dispatchDate = dispatchDate;
    }

    public void setResponsibleUser(User responsibleUser) {
        if (responsibleUser == null) {
            throw new IllegalArgumentException("A responsible user is required.");
        }
        this.responsibleUser = responsibleUser;
    }
}
