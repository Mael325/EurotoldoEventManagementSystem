package ec.edu.espe.eurotoldo.controller;

import java.net.URI;

/** The packaged launcher supplies the origin. Local development keeps its local API. */
final class ApiConfig {
    private ApiConfig() {}

    static String endpoint(String path) {
        String origin = System.getProperty("eurotoldo.api.url", "http://localhost:3000");
        URI uri = URI.create(origin);
        String host = uri.getHost();
        boolean localHttp = "http".equalsIgnoreCase(uri.getScheme())
                && ("localhost".equalsIgnoreCase(host) || "127.0.0.1".equals(host));
        if (host == null || !(localHttp || "https".equalsIgnoreCase(uri.getScheme()))
                || uri.getRawUserInfo() != null || uri.getRawQuery() != null
                || uri.getRawFragment() != null || !uri.getPath().matches("/?")
                || !path.startsWith("/") || path.startsWith("//")) {
            throw new IllegalArgumentException("Dirección de la API no válida.");
        }
        return origin.replaceFirst("/$", "") + path;
    }
}
