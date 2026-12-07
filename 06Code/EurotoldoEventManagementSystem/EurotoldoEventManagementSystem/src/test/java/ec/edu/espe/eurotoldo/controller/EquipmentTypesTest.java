package ec.edu.espe.eurotoldo.controller;

import com.google.gson.JsonObject;
import ec.edu.espe.eurotoldo.model.*;
import java.util.List;
import java.util.Locale;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class EquipmentTypesTest {
    private final EquipmentJsonConverter converter = new EquipmentJsonConverter(GsonFactory.createGson());

    @Test
    void preservesEverySubtypeAndItsRentalData() {
        Category category = new Category(1, "Alquiler", "Eventos");
        List<Equipment> items = List.of(
                new Tent(1, "Carpa", category, 12, 4, "3x3", 8, "Lona"),
                new Chair(2, "Silla", category, 12, 4, "Madera", "Azul"),
                new Table(3, "Mesa", category, 12, 4, "Redonda", 6),
                new Chandelier(4, "Candelabro", category, 12, 4, "Metal", 5),
                new Equipment(5, "Otro", category, 12, 4));
        for (Equipment item : items) {
            item.reserve(1);
            JsonObject json = converter.equipmentToJson(item);
            String type = item.getClass() == Equipment.class ? "GENERAL"
                    : item.getClass().getSimpleName().toUpperCase(Locale.ROOT);
            assertEquals(type, json.get("equipmentType").getAsString());
            Equipment restored = converter.equipmentFromJson(json);
            assertEquals(item.getClass(), restored.getClass());
            assertEquals(json, converter.equipmentToJson(restored));
            assertEquals(3, restored.getAvailableQuantity());
            assertEquals(72, restored.calculateRentalCost(2, 3));
            json.addProperty("equipmentType", item.getEquipmentType());
            assertEquals(item.getClass(), converter.equipmentFromJson(json).getClass());
        }
        assertEquals("Lona", converter.equipmentToJson(items.get(0)).get("material").getAsString());
    }

    @Test
    void readsLegacyEquipmentWithoutTypeOrAvailableQuantity() {
        JsonObject legacy = new JsonObject();
        legacy.addProperty("totalQuantity", 4);
        Equipment restored = converter.equipmentFromJson(legacy);
        assertEquals(Equipment.class, restored.getClass());
        assertEquals(4, restored.getAvailableQuantity());
    }
}
