package org.example;

import com.sun.net.httpserver.HttpServer;
import org.example.config.DatabaseConnection;
import org.example.web.handlers.AuthHandler;
import org.example.web.handlers.StaticFileHandler;
import org.example.web.handlers.UserHandler;

import java.io.IOException;
import java.net.InetSocketAddress;

public class Main {
    public static void main(String[] args) throws IOException {
        System.out.println("Initializing Database...");
        DatabaseConnection.initializeDatabase();

        int port = 8080;
        HttpServer server = HttpServer.create(new InetSocketAddress(port), 0);

        // API Contexts
        server.createContext("/api/login", new AuthHandler());
        server.createContext("/api/register", new AuthHandler());
        server.createContext("/api/users", new UserHandler());

        // Static Files (Frontend)
        server.createContext("/", new StaticFileHandler());

        server.setExecutor(null); // creates a default executor
        server.start();

        System.out.println("Server started on port " + port);
        System.out.println("Visit http://localhost:" + port + "/");
    }
}
