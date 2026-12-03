package ec.edu.espe.eurotoldo.controller;

import ec.edu.espe.eurotoldo.model.UserSession;

/**
 * Maintains the authenticated session while the application is open.
 *
 * @author Juan Alvarez, Anthony Arévalo,
 * Dylan Cumbajin, MosQ, @ESPE
 */
public final class SessionManager {

    private static UserSession currentSession;

    private SessionManager() {
    }

    public static synchronized void startSession(
            UserSession session) {

        if (session == null) {
            throw new IllegalArgumentException(
                    "La sesión no puede ser nula."
            );
        }

        currentSession = session;
    }

    public static synchronized UserSession
            getCurrentSession() {

        return currentSession;
    }

    public static synchronized String getToken() {

        if (currentSession == null) {
            return null;
        }

        return currentSession.getToken();
    }

    public static synchronized boolean isLoggedIn() {
        return currentSession != null;
    }

    public static synchronized boolean isManager() {

        return currentSession != null
                && currentSession.isManager();
    }

    public static synchronized void closeSession() {
        currentSession = null;
    }
}
