package ec.edu.espe.eurotoldo.model;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.BeforeEach;

/**
 *
 * @author Juan Alvarez, MosQ, @ESPE
 */
public class CustomerTest {
    
    private Customer customer;

    @BeforeEach
    public void setUp() {
        customer = new Customer(1, "Juan Perez", "0991234567", "juan@test.com", "Quito");
    }

    @Test
    public void testGetId() {
        assertEquals(1, customer.getId());
    }

    @Test
    public void testSetName() {
        customer.setName("Carlos Perez");
        assertEquals("Carlos Perez", customer.getName());
    }

    @Test
    public void testGetPhone() {
        assertEquals("0991234567", customer.getPhone());
    }

    @Test
    public void testSetPhone() {
        customer.setPhone("0987654321");
        assertEquals("0987654321", customer.getPhone());
    }

    @Test
    public void testGetEmail() {
        assertEquals("juan@test.com", customer.getEmail());
    }

    @Test
    public void testGetCity() {
        assertEquals("Quito", customer.getCity());
    }

    @Test
    public void rejectsNegativeId() {
        assertThrows(IllegalArgumentException.class, () -> customer.setId(-1));
    }

    @Test
    public void rejectsBlankName() {
        assertThrows(IllegalArgumentException.class, () -> customer.setName(" "));
    }

    @Test
    public void rejectsMalformedEmail() {
        assertThrows(IllegalArgumentException.class, () -> customer.setEmail("sin-arroba"));
    }

    @Test
    public void rejectsMissingCity() {
        assertThrows(IllegalArgumentException.class, () -> customer.setCity(null));
    }
}
