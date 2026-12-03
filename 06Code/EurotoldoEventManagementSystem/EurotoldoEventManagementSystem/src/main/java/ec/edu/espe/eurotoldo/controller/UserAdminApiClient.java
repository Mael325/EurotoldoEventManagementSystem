package ec.edu.espe.eurotoldo.controller;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import ec.edu.espe.eurotoldo.model.ManagedUser;
import java.util.ArrayList;
import java.util.Arrays;

/**
 * Connects the manager user interface with the protected users API.
 *
 * @author Juan Alvarez, Anthony Arévalo,
 * Dylan Cumbajin, MosQ, @ESPE
 */
public class UserAdminApiClient extends ApiClient {

    private static final String USERS_URL
            = "http://localhost:3000/api/users";

    private final Gson gson;
    private String lastMessage;

    public UserAdminApiClient() {
        gson = GsonFactory.createGson();
        lastMessage = "";
    }

    public ArrayList<ManagedUser> getUsers() {

        lastMessage = "";

        ApiResponse response = authorizedRequest(
                "GET",
                USERS_URL,
                null
        );

        if (!isSuccessful(response)) {
            return null;
        }

        try {
            JsonArray array = JsonParser
                    .parseString(response.getBody())
                    .getAsJsonArray();

            ArrayList<ManagedUser> users
                    = new ArrayList<>();

            for (JsonElement element : array) {
                users.add(gson.fromJson(
                        element,
                        ManagedUser.class
                ));
            }

            lastMessage
                    = "Usuarios cargados correctamente.";

            return users;

        } catch (RuntimeException exception) {

            lastMessage
                    = "No se pudo interpretar "
                    + "la lista de usuarios.";

            return null;
        }
    }

    public boolean createUser(
            int id,
            String username,
            String fullName,
            char[] password) {

        lastMessage = "";

        String plainPassword
                = password == null
                        ? ""
                        : new String(password);

        try {
            JsonObject data = new JsonObject();

            data.addProperty("id", id);
            data.addProperty(
                    "username",
                    normalize(username)
            );
            data.addProperty(
                    "fullName",
                    normalize(fullName)
            );
            data.addProperty(
                    "password",
                    plainPassword
            );

            return execute(
                    "POST",
                    USERS_URL,
                    gson.toJson(data)
            );

        } finally {
            plainPassword = null;
            clearPassword(password);
        }
    }

    public boolean updateUser(
            int id,
            String username,
            String fullName) {

        lastMessage = "";

        JsonObject data = new JsonObject();

        data.addProperty(
                "username",
                normalize(username)
        );
        data.addProperty(
                "fullName",
                normalize(fullName)
        );

        return execute(
                "PUT",
                USERS_URL + "/" + id,
                gson.toJson(data)
        );
    }

    public boolean setUserStatus(
            int id,
            boolean active) {

        lastMessage = "";

        JsonObject data = new JsonObject();
        data.addProperty("active", active);

        return execute(
                "PUT",
                USERS_URL + "/" + id + "/status",
                gson.toJson(data)
        );
    }

    public boolean changeUserPassword(
            int id,
            char[] password) {

        lastMessage = "";

        String plainPassword
                = password == null
                        ? ""
                        : new String(password);

        try {
            JsonObject data = new JsonObject();

            data.addProperty(
                    "password",
                    plainPassword
            );

            return execute(
                    "PUT",
                    USERS_URL + "/" + id + "/password",
                    gson.toJson(data)
            );

        } finally {
            plainPassword = null;
            clearPassword(password);
        }
    }

    public boolean deleteUser(int id) {

        lastMessage = "";

        return execute(
                "DELETE",
                USERS_URL + "/" + id,
                null
        );
    }

    public String getLastMessage() {

        if (lastMessage == null
                || lastMessage.isBlank()) {

            return "No se pudo completar la operación.";
        }

        return lastMessage;
    }

    private boolean execute(
            String method,
            String address,
            String json) {

        ApiResponse response = authorizedRequest(
                method,
                address,
                json
        );

        return isSuccessful(response);
    }

    private ApiResponse authorizedRequest(
            String method,
            String address,
            String json) {

        String token = SessionManager.getToken();

        if (token == null || token.isBlank()) {

            lastMessage
                    = "No existe una sesión activa.";

            return null;
        }

        return sendAuthorizedRequest(
                method,
                address,
                json,
                token
        );
    }

    private boolean isSuccessful(
            ApiResponse response) {

        if (response == null) {

            if (lastMessage == null
                    || lastMessage.isBlank()) {

                lastMessage
                        = "No se pudo conectar con la API.";
            }

            return false;
        }

        String responseMessage
                = readMessage(response.getBody());

        if (!responseMessage.isBlank()) {
            lastMessage = responseMessage;
        }

        if (response.getStatusCode() >= 200
                && response.getStatusCode() < 300) {

            return true;
        }

        if (lastMessage == null
                || lastMessage.isBlank()) {

            lastMessage
                    = "La API rechazó la operación.";
        }

        return false;
    }

    private String readMessage(String body) {

        if (body == null || body.isBlank()) {
            return "";
        }

        try {
            JsonElement element
                    = JsonParser.parseString(body);

            if (!element.isJsonObject()) {
                return "";
            }

            JsonObject object
                    = element.getAsJsonObject();

            if (!object.has("message")
                    || object.get("message").isJsonNull()) {

                return "";
            }

            return object.get("message").getAsString();

        } catch (RuntimeException exception) {
            return "";
        }
    }

    private String normalize(String value) {
        return value == null ? "" : value.trim();
    }

    private void clearPassword(char[] password) {

        if (password != null) {
            Arrays.fill(password, '\0');
        }
    }
}
