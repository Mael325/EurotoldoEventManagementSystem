package ec.edu.espe.eurotoldo.model;

/**
 * Represents a user managed by the company manager.
 *
 * @author Juan Alvarez, Anthony Arévalo,
 * Dylan Cumbajin, MosQ, @ESPE
 */
public class ManagedUser {

    private int id;
    private String username;
    private String fullName;
    private String role;
    private boolean active;
    private String createdAt;
    private String updatedAt;

    public ManagedUser() {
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

    public String getCreatedAt() {
        return createdAt;
    }

    public String getUpdatedAt() {
        return updatedAt;
    }

    public boolean isManager() {
        return "MANAGER".equalsIgnoreCase(role);
    }

    public String getRoleDisplayName() {
        return isManager()
                ? "Gerente"
                : "Usuario operativo";
    }

    public String getStatusDisplayName() {
        return active ? "Activo" : "Inactivo";
    }
}
