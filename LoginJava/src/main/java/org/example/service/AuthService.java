package org.example.service;

import org.example.dao.UserDAO;
import org.example.model.User;

import java.sql.SQLException;
import java.util.Optional;

public class AuthService {

    private final UserDAO userDAO = new UserDAO();

    public void register(String nombre, String apellidos, String direccion, String rol, String password)
            throws Exception {
        if (userDAO.findByNombre(nombre) != null) {
            throw new Exception("Username already exists");
        }
        User user = new User(nombre, apellidos, direccion, rol, password);
        userDAO.create(user);
    }

    public Optional<User> login(String nombre, String password) throws SQLException {
        User user = userDAO.findByNombre(nombre);
        if (user != null && userDAO.verifyPassword(password, user.getPassword())) {
            return Optional.of(user);
        }
        return Optional.empty();
    }
}
