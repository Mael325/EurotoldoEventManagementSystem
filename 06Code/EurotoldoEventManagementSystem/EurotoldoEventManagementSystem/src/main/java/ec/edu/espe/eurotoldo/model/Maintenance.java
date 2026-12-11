package ec.edu.espe.eurotoldo.model;

import java.time.LocalDate;
import lombok.Getter;
import lombok.ToString;

/**
 *
 * @author Juan Alvarez, Anthony Arévalo, Dylan Cumbajin, MosQ, @ESPE
 */
@Getter
@ToString
public class Maintenance {

    private int id;
    private Equipment equipment;
    private int quantity;
    private String description;
    private LocalDate startDate;
    private LocalDate endDate;
    private String status;

    public Maintenance(int id,
            Equipment equipment,
            int quantity,
            String description,
            LocalDate startDate,
            LocalDate endDate,
            String status) {
        setId(id);
        setEquipment(equipment);
        setQuantity(quantity);
        setDescription(description);
        setStartDate(startDate);
        setEndDate(endDate);
        setStatus(status);
    }

    public void setId(int id) {
        if (id < 0) {
            throw new IllegalArgumentException("The ID cannot be negative.");
        }
        this.id = id;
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

    public void setDescription(String description) {
        this.description = description;
    }

    public void setStartDate(LocalDate startDate) {
        if (startDate == null || (endDate != null && startDate.isAfter(endDate))) {
            throw new IllegalArgumentException("Invalid maintenance start date.");
        }
        this.startDate = startDate;
    }

    public void setEndDate(LocalDate endDate) {
        if (endDate != null && endDate.isBefore(startDate)) {
            throw new IllegalArgumentException("Maintenance cannot end before it starts.");
        }
        this.endDate = endDate;
    }

    public void setStatus(String status) {
        if (status == null || status.isBlank()) {
            throw new IllegalArgumentException("A maintenance status is required.");
        }
        this.status = status;
    }
}
