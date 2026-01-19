package org.example.web.handlers;

import com.sun.net.httpserver.HttpExchange;
import org.example.dao.UserDAO;
import org.example.model.User;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;

public class UserHandler extends BaseHandler {

    private final UserDAO userDAO = new UserDAO();

    @Override
    public void handle(HttpExchange exchange) throws IOException {
        String method = exchange.getRequestMethod();
        String path = exchange.getRequestURI().getPath();

        try {
            if (path.equals("/api/users") || path.equals("/api/users/")) {
                if (method.equals("GET")) {
                    handleList(exchange);
                } else if (method.equals("POST")) {
                    handleCreate(exchange);
                } else if (method.equals("PUT")) {
                    handleUpdate(exchange);
                } else {
                    sendResponse(exchange, 405, "Method Not Allowed");
                }
            } else if (path.startsWith("/api/users/")) {
                // e.g. /api/users/123
                if (method.equals("DELETE")) {
                    handleDelete(exchange, path);
                } else if (method.equals("GET")) {
                    handleGetOne(exchange, path);
                } else {
                    sendResponse(exchange, 405, "Method Not Allowed");
                }
            } else {
                sendResponse(exchange, 404, "Not Found");
            }
        } catch (Exception e) {
            e.printStackTrace();
            sendJson(exchange, 500, "{\"status\":\"error\", \"message\":\"" + e.getMessage() + "\"}");
        }
    }

    private void handleList(HttpExchange exchange) throws IOException, SQLException {
        List<User> users = userDAO.findAll();
        StringBuilder json = new StringBuilder("[");
        for (int i = 0; i < users.size(); i++) {
            User u = users.get(i);
            json.append(userToJson(u));
            if (i < users.size() - 1)
                json.append(",");
        }
        json.append("]");
        sendJson(exchange, 200, json.toString());
    }

    private void handleGetOne(HttpExchange exchange, String path) throws IOException, SQLException {
        int id = getIdFromPath(path);
        User u = userDAO.findById(id);
        if (u != null) {
            sendJson(exchange, 200, userToJson(u));
        } else {
            sendJson(exchange, 404, "{\"status\":\"error\", \"message\":\"User not found\"}");
        }
    }

    private void handleCreate(HttpExchange exchange) throws IOException, SQLException {
        String body = getBody(exchange);
        Map<String, String> params = parseSimpleJson(body);
        User u = new User();
        u.setNombre(params.get("nombre"));
        u.setApellidos(params.get("apellidos"));
        u.setDireccion(params.get("direccion"));
        u.setRol(params.get("rol"));
        u.setPassword(params.get("password"));

        // Validation could go here
        userDAO.create(u);
        sendJson(exchange, 201, "{\"status\":\"success\", \"message\":\"User created\"}");
    }

    private void handleUpdate(HttpExchange exchange) throws IOException, SQLException {
        String body = getBody(exchange);
        Map<String, String> params = parseSimpleJson(body);

        String idStr = params.get("id");
        if (idStr == null) {
            sendJson(exchange, 400, "{\"status\":\"error\", \"message\":\"Missing ID\"}");
            return;
        }

        User u = new User();
        u.setId(Integer.parseInt(idStr));
        u.setNombre(params.get("nombre"));
        u.setApellidos(params.get("apellidos"));
        u.setDireccion(params.get("direccion"));
        u.setRol(params.get("rol"));

        userDAO.update(u);
        sendJson(exchange, 200, "{\"status\":\"success\", \"message\":\"User updated\"}");
    }

    private void handleDelete(HttpExchange exchange, String path) throws IOException, SQLException {
        int id = getIdFromPath(path);
        userDAO.delete(id);
        sendJson(exchange, 200, "{\"status\":\"success\", \"message\":\"User deleted\"}");
    }

    private int getIdFromPath(String path) {
        String[] parts = path.split("/");
        // /api/users/123 -> ["", "api", "users", "123"]
        if (parts.length > 3) {
            try {
                return Integer.parseInt(parts[3]);
            } catch (NumberFormatException e) {
                return -1;
            }
        }
        return -1;
    }

    private String userToJson(User u) {
        return "{" +
                "\"id\":" + u.getId() + "," +
                "\"nombre\":\"" + u.getNombre() + "\"," +
                "\"apellidos\":\"" + u.getApellidos() + "\"," +
                "\"direccion\":" + (u.getDireccion() != null ? "\"" + u.getDireccion() + "\"" : "null") + "," +
                "\"rol\":\"" + u.getRol() + "\"," +
                "\"fecha_registro\":\"" + (u.getFechaRegistro() != null ? u.getFechaRegistro().toString() : "") + "\"" +
                "}";
    }
}
