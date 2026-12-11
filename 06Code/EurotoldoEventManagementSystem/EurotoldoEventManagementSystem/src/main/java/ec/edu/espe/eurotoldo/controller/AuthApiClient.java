package ec.edu.espe.eurotoldo.controller;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import ec.edu.espe.eurotoldo.model.UserSession;
import java.util.Arrays;

/**
 * Connects the Java login with the authentication API.
 *
 * @author Juan Alvarez, Anthony Arévalo,
 * Dylan Cumbajin, MosQ, @ESPE
 */
public class AuthApiClient extends ApiClient {

    private static final String API_URL
            = ApiConfig.endpoint("/health/ready");
    private static final String LOGIN_URL
            = ApiConfig.endpoint("/api/auth/login");

    private final Gson gson;
    private String lastMessage;

    public AuthApiClient() {
        gson = GsonFactory.createGson();
        lastMessage = "";
    }

    public UserSession login(
            String username,
            char[] password) {

        lastMessage = "";

        String normalizedUsername
                = username == null
                        ? ""
                        : username.trim();

        if (normalizedUsername.isEmpty()
                || password == null
                || password.length == 0) {

            clearPassword(password);

            lastMessage
                    = "Ingrese el usuario y la contraseña.";

            return null;
        }

        String plainPassword
                = new String(password);

        try {
            JsonObject loginData
                    = new JsonObject();

            loginData.addProperty(
                    "username",
                    normalizedUsername
            );

            loginData.addProperty(
                    "password",
                    plainPassword
            );

            ApiResponse response = sendRequest(
                    "POST",
                    LOGIN_URL,
                    gson.toJson(loginData)
            );

            if (response == null) {

                lastMessage
                        = "No se pudo conectar con la API. "
                        + "Verifique que el servidor esté activo.";

                return null;
            }

            if (response.getBody() == null
                    || response.getBody().isBlank()) {

                lastMessage
                        = "La API devolvió una respuesta vacía.";

                return null;
            }

            JsonObject responseJson = JsonParser
                    .parseString(response.getBody())
                    .getAsJsonObject();

            lastMessage = readString(
                    responseJson,
                    "message"
            );

            if (response.getStatusCode() != 200) {

                if (lastMessage.isBlank()) {
                    lastMessage
                            = "No se pudo iniciar sesión.";
                }

                return null;
            }

            JsonObject userJson = responseJson
                    .getAsJsonObject("user");

            String token = readString(
                    responseJson,
                    "token"
            );

            if (userJson == null
                    || token.isBlank()) {

                lastMessage
                        = "La respuesta de autenticación "
                        + "está incompleta.";

                return null;
            }

            return new UserSession(
                    userJson.get("id").getAsInt(),
                    readString(userJson, "username"),
                    readString(userJson, "fullName"),
                    readString(userJson, "role"),
                    userJson.get("active")
                            .getAsBoolean(),
                    token
            );

        } catch (RuntimeException exception) {

            lastMessage
                    = "No se pudo interpretar "
                    + "la respuesta de la API.";

            return null;

        } finally {

            plainPassword = null;
            clearPassword(password);
        }
    }

    public boolean isApiAvailable() {
        ApiResponse response = sendRequest(
                "GET",
                API_URL,
                null
        );

        return response != null
                && response.getStatusCode() == 200;
    }

    public String getLastMessage() {

        if (lastMessage == null
                || lastMessage.isBlank()) {

            return "No se pudo iniciar sesión.";
        }

        return lastMessage;
    }

    private String readString(
            JsonObject json,
            String property) {

        if (json == null
                || !json.has(property)
                || json.get(property).isJsonNull()) {

            return "";
        }

        return json.get(property).getAsString();
    }

    private void clearPassword(char[] password) {

        if (password != null) {
            Arrays.fill(password, '\0');
        }
    }
}
