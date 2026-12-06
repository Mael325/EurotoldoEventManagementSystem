package ec.edu.espe.eurotoldo.model.options;

/**
 *
 * @author Juan Alvarez, MosQ, @ESPE
 */
public class EquipmentOption {
    private final int id;
    private final String displayName;

    public EquipmentOption(int id, String displayName) {
        this.id = id;
        this.displayName = displayName;
    }

    public int getId() {
        return id;
    }

    public String getDisplayName() {
        return displayName;
    }

    @Override
    public String toString() {
        return id + " - " + displayName;
    }
}