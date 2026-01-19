package org.example.web.handlers;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.URI;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

public class StaticFileHandler implements HttpHandler {

    @Override
    public void handle(HttpExchange exchange) throws IOException {
        String requestPath = exchange.getRequestURI().getPath();
        System.out.println("StaticFileHandler: Requested " + requestPath);

        // Default to index.html if root
        if (requestPath.equals("/")) {
            requestPath = "/index.html";
        }

        // Remove leading slash
        if (requestPath.startsWith("/")) {
            requestPath = requestPath.substring(1);
        }

        // Mapping to resources/web
        String resourcePath = "web/" + requestPath;
        System.out.println("StaticFileHandler: Looking for " + resourcePath);

        // Use the current class loader
        ClassLoader cl = Thread.currentThread().getContextClassLoader();
        if (cl == null)
            cl = getClass().getClassLoader();

        InputStream is = cl.getResourceAsStream(resourcePath);

        if (is == null) {
            // Try adding .html if missing
            if (!resourcePath.endsWith(".html")) {
                String htmlPath = resourcePath + ".html";
                System.out.println("StaticFileHandler: Trying " + htmlPath);
                is = cl.getResourceAsStream(htmlPath);
            }
        }

        if (is == null) {
            System.out.println("StaticFileHandler: 404 Not Found for " + resourcePath);
            String response = "404 (Not Found) - " + resourcePath;
            exchange.sendResponseHeaders(404, response.length());
            try (OutputStream os = exchange.getResponseBody()) {
                os.write(response.getBytes());
            }
        } else {
            // Basic MIME types (expanded)
            String mimeType = "text/html";
            if (requestPath.endsWith(".css"))
                mimeType = "text/css";
            else if (requestPath.endsWith(".js"))
                mimeType = "application/javascript";
            else if (requestPath.endsWith(".png"))
                mimeType = "image/png";
            else if (requestPath.endsWith(".jpg"))
                mimeType = "image/jpeg";
            else if (requestPath.endsWith(".ico"))
                mimeType = "image/x-icon";

            exchange.getResponseHeaders().set("Content-Type", mimeType);
            exchange.sendResponseHeaders(200, 0);

            try (OutputStream os = exchange.getResponseBody()) {
                byte[] buffer = new byte[4096];
                int count;
                while ((count = is.read(buffer)) != -1) {
                    os.write(buffer, 0, count);
                }
            }
        }
    }
}
