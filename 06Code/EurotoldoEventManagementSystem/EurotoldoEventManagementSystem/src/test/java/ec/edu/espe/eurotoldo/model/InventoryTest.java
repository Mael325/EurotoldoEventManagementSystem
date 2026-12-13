package ec.edu.espe.eurotoldo.model;

import java.util.ArrayList;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.BeforeEach;

/**
 *
 * @author Juan Alvarez, Anthony Arévalo, Dylan Cumbajin, MosQ, @ESPE
 */

public class InventoryTest {
    
  private Inventory inventory;

    @BeforeEach
    public void setUp() {
        inventory = new Inventory(new ArrayList<>());
    }

    @Test
    public void testAddEquipment() {
        Equipment eq = new Equipment(1, "Carpa 10x10", new Category(1, "General", "Categoria general"), 15);
        boolean result = inventory.addEquipment(eq);
        assertTrue(result);
    }

    @Test
    public void testAddMultipleEquipment() {
        Equipment eq1 = new Equipment(1, "Carpa 10x10", new Category(1, "General", "Categoria general"), 5);
        Equipment eq2 = new Equipment(2, "Silla Plegable", new Category(1, "General", "Categoria general"), 100);
        inventory.addEquipment(eq1);
        boolean result = inventory.addEquipment(eq2);
        assertTrue(result);
    }

    @Test
    public void testFindEquipmentById() {
        Equipment eq = new Equipment(10, "Mesa Redonda", new Category(1, "General", "Categoria general"), 20);
        inventory.addEquipment(eq);
        Equipment found = inventory.findEquipmentById(10);
        assertNotNull(found);
    }

    @Test
    public void testAddZeroQuantityEquipment() {
        Equipment eq = new Equipment(3, "Pantalla LED", new Category(1, "General", "Categoria general"), 0);
        boolean result = inventory.addEquipment(eq);
        assertTrue(result);
    }

    @Test
    public void testGetEquipmentList() {
        inventory.addEquipment(new Equipment(1, "Generador", new Category(1, "General", "Categoria general"), 2));
        assertEquals(1, inventory.getEquipmentList().size());
    }

    @Test
    public void testFindLastEquipment() {
        inventory.addEquipment(new Equipment(1, "A1", new Category(1, "General", "Categoria general"), 10));
        inventory.addEquipment(new Equipment(2, "A2", new Category(1, "General", "Categoria general"), 10));
        Equipment found = inventory.findEquipmentById(2);
        assertNotNull(found);
    }

    @Test
    public void testAddNullEquipment_ShouldReturnFalse() {
        boolean result = inventory.addEquipment(null);
        assertFalse(result, "Adding null equipment must return false.");
    }

    @Test
    public void testAddDuplicateIdEquipment_ShouldReturnFalse() {
        inventory.addEquipment(new Equipment(1, "Blue Tent", new Category(1, "General", "Categoria general"), 10));
        boolean result = inventory.addEquipment(new Equipment(1, "Red Tent", new Category(1, "General", "Categoria general"), 5));
        assertFalse(result, "Adding duplicate equipment ID must return false.");
    }

    @Test
    public void testAddNegativeQuantityEquipment_ShouldThrowException() {
        assertThrows(IllegalArgumentException.class, () -> {
            new Equipment(99, "Silla", new Category(1, "General", "Categoria general"), -5);
        });
    }

    @Test
    public void testFindNonExistentEquipment_ShouldReturnNull() {
        Equipment found = inventory.findEquipmentById(999);
        assertNull(found, "Searching non-existent ID must return null.");
    }
}