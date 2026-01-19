package org.example.web.handlers;

import com.sun.net.httpserver.HttpExchange;
import org.example.service.AuthService;
import org.example.model.User;
import java.io.IOException;
import java.util.Map;
import java.util.Optional;

public class AuthHandler extends BaseHandler {

    private final AuthService authService = new AuthService();

    @Override
    public void handle(HttpExchange exchange) throws IOException {
        String path = exchange.getRequestURI().getPath();
        String method = exchange.getRequestMethod();

        try {
            if (path.endsWith("/api/login") && method.equals("POST")) {
                handleLogin(exchange);
            } else if (path.endsWith("/api/register") && method.equals("POST")) {
                handleRegister(exchange);
            } else {
                sendResponse(exchange, 404, "Not Found");
            }
        } catch (Exception e) {
            e.printStackTrace();
            sendResponse(exchange, 500, "Internal Server Error: " + e.getMessage());
        }
    }

    private void handleLogin(HttpExchange exchange) throws IOException {
        String body = getBody(exchange);
        // Expecting JSON: {"nombre": "...", "password": "..."}
        Map<String, String> params = parseSimpleJson(body);

        String nombre = params.get("nombre");
        String password = params.get("password");

        try {
            Optional<User> userOpt = authService.login(nombre, password);
            if (userOpt.isPresent()) {
                String response = "{\"status\":\"success\", \"message\":\"Login successful\", \"user\":{\"id\":"
                        + userOpt.get().getId() + ", \"nombre\":\"" + userOpt.get().getNombre() + "\", \"rol\":\""
                        + userOpt.get().getRol() + "\"}}";
                sendJson(exchange, 200, response);
            } else {
                sendJson(exchange, 401, "{\"status\":\"error\", \"message\":\"Invalid credentials\"}");
            }
        } catch (Exception e) {
            sendJson(exchange, 500, "{\"status\":\"error\", \"message\":\"Server error\"}");
        }
    }

    private void handleRegister(HttpExchange exchange) throws IOException {
        String body = getBody(exchange);
        Map<String, String> params = parseSimpleJson(body);

        String nombre = params.get("nombre");
        String apellidos = params.get("apellidos");
        String direccion = params.get("direccion");
        String rol = params.get("rol");
        String password = params.get("password");

        if (rol == null || rol.isEmpty())
            rol = "USER";

        try {
            authService.register(nombre, apellidos, direccion, rol, password);
            sendJson(exchange, 201, "{\"status\":\"success\", \"message\":\"User registered\"}");
        } catch (Exception e) {
            sendJson(exchange, 400, "{\"status\":\"error\", \"message\":\"" + e.getMessage() + "\"}");
        }
    }
}
