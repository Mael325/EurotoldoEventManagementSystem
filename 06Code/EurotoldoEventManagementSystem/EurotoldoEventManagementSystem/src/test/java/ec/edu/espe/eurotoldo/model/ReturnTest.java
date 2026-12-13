package ec.edu.espe.eurotoldo.model;

import java.time.LocalDate;
import java.util.ArrayList;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class ReturnTest {
    private Return value;
    private final LocalDate date = LocalDate.of(2026, 11, 1);

    @BeforeEach
    public void setUp() {
        User operator = new User(1, "luis", "clave123", "Luis", UserRole.OPERATIONAL_STAFF, true);
        Dispatch dispatch = new Dispatch(
                1,
                new Reservation(1, new Customer(1, "Ana", "0991234567", "ana@example.com", "Quito"), new Event(1, "Feria", "Quito", date, date.plusDays(1)), "Confirmada", date, new ArrayList<>()),
                new Equipment(1, "Mesa", new Category(1, "General", "Categoria general"), 20),
                10,
                date,
                operator
        );
        value = new Return(1, dispatch, 8, 2, date.plusDays(1), operator);
    }

    @Test
    public void testValidReturnedQuantity() {
        assertEquals(8, value.getReturnedQuantity());
    }

    @Test
    public void testZeroDamageBoundary() {
        value.setDamagedQuantity(0);
        assertEquals(0, value.getDamagedQuantity());
    }

    @Test
    public void testCompleteUndamagedReturn() {
        value.setDamagedQuantity(0);
        value.setReturnedQuantity(10);
        assertEquals(10, value.getReturnedQuantity());
    }

    

    

    

    

    

    

    
}