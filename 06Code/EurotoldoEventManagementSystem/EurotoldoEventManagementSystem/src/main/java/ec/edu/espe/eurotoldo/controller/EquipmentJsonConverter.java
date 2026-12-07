package ec.edu.espe.eurotoldo.controller;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import java.util.Locale;
import ec.edu.espe.eurotoldo.model.Chair;
import ec.edu.espe.eurotoldo.model.Chandelier;
import ec.edu.espe.eurotoldo.model.Equipment;
import ec.edu.espe.eurotoldo.model.Table;
import ec.edu.espe.eurotoldo.model.Tent;

/**
 *
 * @author Juan Alvarez, Anthony Arévalo, Dylan Cumbajin, MosQ, @ESPE
 */
public class EquipmentJsonConverter {

    private final Gson gson;

    public EquipmentJsonConverter(Gson gson) {
        this.gson = gson;
    }

    public JsonObject equipmentToJson(
            Equipment equipment) {

        JsonObject equipmentJson = gson.toJsonTree(
                equipment,
                equipment.getClass()
        ).getAsJsonObject();

        equipmentJson.addProperty(
                "equipmentType",
                "General Equipment".equals(equipment.getEquipmentType())
                        ? "GENERAL" : equipment.getEquipmentType().toUpperCase(Locale.ROOT)
        );

        return equipmentJson;
    }

    public Equipment equipmentFromJson(
            JsonObject equipmentJson) {

        var type = equipmentJson.get("equipmentType");
        String equipmentType = type == null || type.isJsonNull()
                ? "GENERAL" : type.getAsString().trim().toUpperCase(Locale.ROOT);
        Class<? extends Equipment> equipmentClass = switch (equipmentType) {
            case "TENT" -> Tent.class;
            case "CHAIR" -> Chair.class;
            case "TABLE" -> Table.class;
            case "CHANDELIER" -> Chandelier.class;
            default -> Equipment.class;
        };
        Equipment equipment = gson.fromJson(equipmentJson, equipmentClass);

        if (!equipmentJson.has("availableQuantity")) {

            equipment.setAvailableQuantity(
                    equipment.getTotalQuantity()
            );
        }

        return equipment;
    }
}