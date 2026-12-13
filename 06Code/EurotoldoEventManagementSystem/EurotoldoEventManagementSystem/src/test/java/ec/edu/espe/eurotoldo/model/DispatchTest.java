package ec.edu.espe.eurotoldo.model;

import java.time.LocalDate;
import java.util.ArrayList;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class DispatchTest {
    private Dispatch value;
    private final LocalDate date = LocalDate.of(2026, 11, 1);

    @BeforeEach
    public void setUp() {
        value = new Dispatch(
                1,
                new Reservation(1, new Customer(1, "Ana", "0991234567", "ana@example.com", "Quito"), new Event(1, "Feria", "Quito", date, date.plusDays(1)), "Confirmada", date, new ArrayList<>()),
                new Equipment(1, "Mesa", new Category(1, "General", "Categoria general"), 20),
                10,
                date,
                new User(1, "luis", "clave123", "Luis", UserRole.OPERATIONAL_STAFF, true)
        );
    }

    @Test
    public void testValidQuantity() {
        assertEquals(10, value.getQuantity());
    }

    @Test
    public void testChangeDate() {
        value.setDispatchDate(date.plusDays(1));
        assertEquals(date.plusDays(1), value.getDispatchDate());
    }

    @Test
    public void testQuantityAtStockBoundary() {
        value.setQuantity(20);
        assertEquals(20, value.getQuantity());
    }

    

    

    

    

    

    

    
}