package com.student.result;

import com.sun.net.httpserver.HttpServer;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import com.student.result.api.StudentApi;
import com.student.result.service.StudentService;
import com.student.result.storage.StudentRepository;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.Executors;

/**
 * Starts the mini Student Result Management System backend.
 *
 * - Java backend provides API endpoints + serves frontend static files.
 * - Frontend calls /api endpoints to add/load student results.
 */
public class MainServer {

    public static void main(String[] args) throws Exception {
        int port = 8080;

        StudentRepository repository = new StudentRepository();
        StudentService service = new StudentService(repository);

        HttpServer server = HttpServer.create(new InetSocketAddress(port), 0);
        server.setExecutor(Executors.newCachedThreadPool());

        // API contexts
        StudentApi api = new StudentApi(service);
        server.createContext("/api/students", api);
        server.createContext("/api/students/", api);

        // Frontend static files
        server.createContext("/", new StaticFileHandler());

        server.start();
        System.out.println("Student Result Management System running at http://localhost:" + port);
    }

    /**
     * Simple static file server for files under classpath /static/.
     */
    private static class StaticFileHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            if (!"GET".equalsIgnoreCase(exchange.getRequestMethod())) {
                sendText(exchange, 405, "Method not allowed.");
                return;
            }

            String requestPath = exchange.getRequestURI().getPath();
            if (requestPath == null) {
                sendText(exchange, 404, "Not found.");
                return;
            }

            if ("/".equals(requestPath)) {
                requestPath = "/index.html";
            }

            // Prevent path traversal.
            if (requestPath.contains("..")) {
                sendText(exchange, 400, "Invalid path.");
                return;
            }

            String resourcePath = "/static" + requestPath;

            try (InputStream is = MainServer.class.getResourceAsStream(resourcePath)) {
                if (is == null) {
                    sendText(exchange, 404, "Not found.");
                    return;
                }
                // Read fully so we can send a correct Content-Length.
                // This avoids returning 0 bytes in some PowerShell/browser cases.
                byte[] bytes = is.readAllBytes();

                exchange.getResponseHeaders().set("Content-Type", contentTypeFor(requestPath));
                exchange.sendResponseHeaders(200, bytes.length);

                try (OutputStream os = exchange.getResponseBody()) {
                    os.write(bytes);
                }
            }
        }

        private String contentTypeFor(String path) {
            String lower = path.toLowerCase();
            if (lower.endsWith(".html")) return "text/html; charset=utf-8";
            if (lower.endsWith(".css")) return "text/css; charset=utf-8";
            if (lower.endsWith(".js")) return "application/javascript; charset=utf-8";
            if (lower.endsWith(".json")) return "application/json; charset=utf-8";
            if (lower.endsWith(".png")) return "image/png";
            if (lower.endsWith(".jpg") || lower.endsWith(".jpeg")) return "image/jpeg";
            if (lower.endsWith(".gif")) return "image/gif";
            return "application/octet-stream";
        }

        private void sendText(HttpExchange exchange, int status, String text) throws IOException {
            byte[] bytes = text.getBytes(StandardCharsets.UTF_8);
            exchange.getResponseHeaders().set("Content-Type", "text/plain; charset=utf-8");
            exchange.sendResponseHeaders(status, bytes.length);
            try (OutputStream os = exchange.getResponseBody()) {
                os.write(bytes);
            }
        }
    }
}

