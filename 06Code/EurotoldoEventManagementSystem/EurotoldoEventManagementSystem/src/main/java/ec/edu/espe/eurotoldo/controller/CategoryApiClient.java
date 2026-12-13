package ec.edu.espe.eurotoldo.controller;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import ec.edu.espe.eurotoldo.model.Category;
import java.util.Arrays;
import java.util.List;

final class CategoryApiClient extends ApiClient {

    private static final String CATEGORIES_URL = "http://localhost:3000/api/categories";
    private final Gson gson = GsonFactory.createGson();

    List<Category> getCategories() {
        return Arrays.asList(read(request("GET", "", null, 200), Category[].class));
    }

    Category getCategory(int id) {
        return read(request("GET", "/" + id, null, 200), Category.class);
    }

    Category createCategory(String name, String description) {
        return read(request("POST", "", payload(name, description), 201), Category.class);
    }

    Category updateCategory(int id, String name, String description) {
        return read(request("PUT", "/" + id, payload(name, description), 200), Category.class);
    }

    void deleteCategory(int id) {
        request("DELETE", "/" + id, null, 200);
    }

    private String payload(String name, String description) {
        JsonObject data = new JsonObject();
        data.addProperty("name", name);
        data.addProperty("description", description);
        return gson.toJson(data);
    }

    private String request(String method, String path, String json, int expectedStatus) {
        ApiResponse response = sendAuthorizedRequest(
                method, CATEGORIES_URL + path, json, SessionManager.getToken());
        if (response == null) {
            throw new IllegalStateException("La API de categorías no responde. Verifique la conexión.");
        }
        int status = response.getStatusCode();
        if (status == expectedStatus) {
            return response.getBody();
        }
        String message = switch (status) {
            case 400 -> "Revise los datos de la categoría.";
            case 401 -> "Se necesita una sesión válida. Vuelva a iniciar sesión.";
            case 403 -> "Su usuario no tiene permisos para esta operación.";
            case 404 -> "La categoría ya no existe.";
            case 409 -> "El cambio entra en conflicto con los datos existentes.";
            default -> "La API no pudo completar la operación de categorías (HTTP " + status + ").";
        };
        if (status == 400 || status == 409) {
            try {
                JsonObject error = gson.fromJson(response.getBody(), JsonObject.class);
                if (error != null && error.has("message") && error.get("message").isJsonPrimitive()) {
                    message = error.get("message").getAsString();
                }
            } catch (JsonParseException ignored) {
                // Keep the message associated with the HTTP status.
            }
        }
        throw new IllegalStateException(message);
    }

    private <T> T read(String body, Class<T> type) {
        try {
            T data = gson.fromJson(body, type);
            if (data != null) {
                return data;
            }
        } catch (JsonParseException ignored) {
            // Treat an unreadable response as a failed operation.
        }
        throw new IllegalStateException("La API devolvió una respuesta de categorías inválida.");
    }
}
