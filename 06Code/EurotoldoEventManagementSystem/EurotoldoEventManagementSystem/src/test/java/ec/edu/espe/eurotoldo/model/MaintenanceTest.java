package ec.edu.espe.eurotoldo.model;

import java.time.LocalDate;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class MaintenanceTest {
    private Maintenance value;
    private final LocalDate date = LocalDate.of(2026, 11, 1);

    @BeforeEach
    public void setUp() {
        value = new Maintenance(1, new Equipment(1, "Mesa", new Category(1, "General", "Categoria general"), 20), 2, "Limpieza", date, date.plusDays(1), "Pendiente");
    }

    @Test
    public void testValidQuantity() {
        assertEquals(2, value.getQuantity());
    }

    @Test
    public void testSameDayBoundary() {
        value.setEndDate(date);
        assertEquals(value.getStartDate(), value.getEndDate());
    }

    @Test
    public void testChangeDescription() {
        value.setDescription("Reparación");
        assertEquals("Reparación", value.getDescription());
    }

    @Test
    public void testQuantityAtStockBoundary() {
        value.setQuantity(20);
        assertEquals(20, value.getQuantity());
    }

    

    

    

    

    

    
}
