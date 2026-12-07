package ec.edu.espe.eurotoldo.model;

/**
 *
 * @author Juan Alvarez, Anthony Arévalo, Dylan Cumbajin, MosQ, @ESPE
 */
public class Tent extends Equipment {

    private String size;
    private int capacity;
    private String material;

    public Tent() {
    }

    public Tent(int id, String name, Category category,
            double rentalPrice, int totalQuantity,
            String size, int capacity) {

        super(id, name, category, rentalPrice, totalQuantity);
        setSize(size);
        setCapacity(capacity);
    }

    public Tent(int id, String name, Category category,
            double rentalPrice, int totalQuantity,
            String size, int capacity, String material) {
        this(id, name, category, rentalPrice, totalQuantity, size, capacity);
        setMaterial(material);
    }

    public String getMaterial() {
        return material;
    }

    public void setMaterial(String material) {
        if (material == null || material.isBlank()) {
            throw new IllegalArgumentException("The tent material cannot be empty.");
        }
        this.material = material.trim();
    }

    @Override
    public String getEquipmentType() {
        return "Tent";
    }

    public String getSize() {
        return size;
    }

    public void setSize(String size) {

        if (size == null || size.isBlank()) {
            throw new IllegalArgumentException(
                    "The tent size cannot be empty.");
        }

        this.size = size;
    }

    public int getCapacity() {
        return capacity;
    }

    public void setCapacity(int capacity) {

        if (capacity <= 0) {
            throw new IllegalArgumentException(
                    "The tent capacity must be greater than zero.");
        }

        this.capacity = capacity;
    }

    @Override
    public String toString() {
        return "Tent{"
                + super.toString()
                + ", size=" + size
                + ", capacity=" + capacity
                + '}';
    }
}