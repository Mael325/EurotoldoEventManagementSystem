package ec.edu.espe.eurotoldo.model;

import java.time.LocalDate;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

/**
 *
 * @author Juan Alvarez, Anthony Arévalo, Dylan Cumbajin, MosQ, @ESPE
 */
@Getter
@Setter
@ToString

public class Maintenance {

    private int id;
    private Equipment equipment;
    private int quantity;
    private String description;
    private LocalDate startDate;
    private LocalDate endDate;
    private String status;

    public Maintenance(int id, Equipment equipment, int quantity, String description,
            LocalDate startDate, LocalDate endDate, String status) {
        Equipment.validateStockQuantity(equipment, quantity);
        this.id = id;
        this.equipment = equipment;
        this.quantity = quantity;
        this.description = description;
        setStartDate(startDate);
        setEndDate(endDate);
        setStatus(status);
    }

    public void setEquipment(Equipment equipment) {
        Equipment.validateStockQuantity(equipment, quantity);
        this.equipment = equipment;
    }

    public void setQuantity(int quantity) {
        Equipment.validateStockQuantity(equipment, quantity);
        this.quantity = quantity;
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
            throw new IllegalArgumentException("Maintenance status is required.");
        }
        this.status = status;
    }
}
