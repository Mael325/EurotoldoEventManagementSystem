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

public class Damage {

    private int id;
    private Equipment equipment;
    private int quantity;
    private String description;
    private LocalDate reportedDate;
    private String status;

    public Damage(int id, Equipment equipment, int quantity, String description,
            LocalDate reportedDate, String status) {
        Equipment.validateStockQuantity(equipment, quantity);
        this.id = id;
        this.equipment = equipment;
        this.quantity = quantity;
        this.description = description;
        this.reportedDate = reportedDate;
        this.status = status;
    }

    public void setEquipment(Equipment equipment) {
        Equipment.validateStockQuantity(equipment, quantity);
        this.equipment = equipment;
    }

    public void setQuantity(int quantity) {
        Equipment.validateStockQuantity(equipment, quantity);
        this.quantity = quantity;
    }
}
