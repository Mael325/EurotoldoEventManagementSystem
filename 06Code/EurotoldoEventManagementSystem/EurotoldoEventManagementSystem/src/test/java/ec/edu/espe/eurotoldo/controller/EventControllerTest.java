package ec.edu.espe.eurotoldo.controller;

import ec.edu.espe.eurotoldo.model.Event;
import java.lang.reflect.Field;
import java.time.LocalDate;
import java.util.ArrayList;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.BeforeEach;

public class EventControllerTest {

    private EventController controller;

    @BeforeEach
    public void setUp() throws Exception {
        controller = new EventController();
        Field apiField = EventController.class.getDeclaredField("apiClient");
        apiField.setAccessible(true);
        apiField.set(controller, new EventApiClient() {
            @Override
            public boolean addEvent(Event event) { return true; }
            @Override
            public boolean updateEvent(Event event) { return true; }
            @Override
            public boolean deleteEvent(int id) { return true; }
        });
    }

    @Test
    public void testAddEvent() {
        Event event = new Event(1, "Boda Real", "Quito Tenis",
                LocalDate.of(2026, 6, 10), LocalDate.of(2026, 6, 12));
        assertTrue(controller.addEvent(event));
    }

    @Test
    public void testAddEventSameDates() {
        Event event = new Event(2, "Conferencia Tech", "Auditorio ESPE",
                LocalDate.of(2026, 7, 15), LocalDate.of(2026, 7, 15));
        assertTrue(controller.addEvent(event));
    }

    @Test
    public void testFindEventById() {
        Event event = new Event(3, "Fiesta Corporativa", "Hotel Marriott",
                LocalDate.of(2026, 8, 20), LocalDate.of(2026, 8, 21));
        controller.addEvent(event);
        assertNotNull(controller.findEventById(3));
    }

    @Test
    public void testUpdateEvent() {
        Event original = new Event(4, "Graduacion", "Campus Cumbaya",
                LocalDate.of(2026, 9, 1), LocalDate.of(2026, 9, 2));
        controller.addEvent(original);
        Event updatedInfo = new Event(4, "Graduacion ESPE", "Salon Principal",
                LocalDate.of(2026, 9, 1), LocalDate.of(2026, 9, 3));
        assertTrue(controller.updateEvent(updatedInfo));
    }

    @Test
    public void testGetEvents() {
        controller.addEvent(new Event(5, "Aniversario", "Cumbaya", LocalDate.of(2026, 10, 1), LocalDate.of(2026, 10, 2)));
        assertNotNull(controller.getEvents());
    }

    @Test
    public void testSaveAndLoadEvents() {
        EventFileManager fileManager = new EventFileManager();
        Event event = new Event(7, "Expo Feria", "Centro de Exposiciones",
                LocalDate.of(2026, 12, 1), LocalDate.of(2026, 12, 5));
        ArrayList<Event> events = new ArrayList<>();
        events.add(event);
        fileManager.saveEvents(events);
        assertNotNull(fileManager.loadEvents());
    }

    @Test
    public void testAddNullEvent_ShouldReturnFalse() {
        assertFalse(controller.addEvent(null));
    }

    @Test
    public void testAddDuplicateIdEvent_ShouldReturnFalse() {
        Event e1 = new Event(8, "Concert 1", "Stadium", LocalDate.of(2026, 6, 1), LocalDate.of(2026, 6, 2));
        controller.addEvent(e1);
        Event e2 = new Event(8, "Concert 2", "Coliseum", LocalDate.of(2026, 6, 5), LocalDate.of(2026, 6, 6));
        assertFalse(controller.addEvent(e2));
    }

    @Test
    public void testAddEmptyLocationEvent_ShouldThrowException() {
        assertThrows(IllegalArgumentException.class, () -> {
            new Event(9, "Private Meeting", "   ",
                    LocalDate.of(2026, 7, 1), LocalDate.of(2026, 7, 2));
        });
    }

    @Test
    public void testAddInvalidDatesEvent_ShouldThrowException() {
        assertThrows(IllegalArgumentException.class, () -> {
            new Event(10, "Book Fair", "Metropolitan Park",
                    LocalDate.of(2026, 8, 10), LocalDate.of(2026, 8, 5));
        });
    }
}