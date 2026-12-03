package ec.edu.espe.eurotoldo.model;

/**
 * Stores the authenticated user information.
 *
 * @author Juan Alvarez, Anthony Arévalo,
 * Dylan Cumbajin, MosQ, @ESPE
 */
public final class UserSession {

    private final int id;
    private final String username;
    private final String fullName;
    private final String role;
    private final boolean active;
    private final String token;

    public UserSession(
            int id,
            String username,
            String fullName,
            String role,
            boolean active,
            String token) {

        this.id = id;
        this.username = username;
        this.fullName = fullName;
        this.role = role;
        this.active = active;
        this.token = token;
    }

    public int getId() {
        return id;
    }

    public String getUsername() {
        return username;
    }

    public String getFullName() {
        return fullName;
    }

    public String getRole() {
        return role;
    }

    public boolean isActive() {
        return active;
    }

    public String getToken() {
        return token;
    }

    public boolean isManager() {
        return "MANAGER".equalsIgnoreCase(role);
    }

    public String getRoleDisplayName() {

        if (isManager()) {
            return "Gerente";
        }

        return "Usuario operativo";
    }
}
