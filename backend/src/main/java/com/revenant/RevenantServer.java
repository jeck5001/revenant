package com.revenant;

import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.ThreadLocalRandom;

/** Dependency-free demo server: serves the frontend and a small JSON API. */
public final class RevenantServer {

    private static final List<DeadLetter> GRAVEYARD = new CopyOnWriteArrayList<>();

    public static void main(String[] args) throws IOException {
        seedGraveyard();
        HttpServer server = HttpServer.create(new InetSocketAddress(8080), 0);
        server.createContext("/api/dead-letters", exchange -> {
            StringBuilder json = new StringBuilder("[");
            for (int i = 0; i < GRAVEYARD.size(); i++) {
                DeadLetter letter = GRAVEYARD.get(i);
                Diagnosis diagnosis = DiagnosisEngine.diagnose(letter);
                if (i > 0) {
                    json.append(",");
                }
                json.append("{\"id\":\"").append(letter.id()).append("\"")
                        .append(",\"topic\":\"").append(letter.topic()).append("\"")
                        .append(",\"key\":\"").append(letter.key()).append("\"")
                        .append(",\"cause\":\"").append(diagnosis.cause()).append("\"")
                        .append(",\"evidence\":\"").append(escape(diagnosis.evidence())).append("\"")
                        .append(",\"fix\":\"").append(escape(diagnosis.suggestedFix())).append("\"}");
            }
            json.append("]");
            respond(exchange, json.toString(), "application/json");
        });
        server.createContext("/", exchange -> {
            String uriPath = exchange.getRequestURI().getPath();
            String relative = (uriPath == null || uriPath.equals("/")) ? "index.html" : uriPath.substring(1);
            Path root = Path.of("frontend").toAbsolutePath().normalize();
            Path file = root.resolve(relative).normalize();
            if (file.startsWith(root) && Files.isRegularFile(file)) {
                respond(exchange, Files.readString(file), contentType(file));
            } else if (Files.exists(root.resolve("index.html"))) {
                byte[] body = "Not found".getBytes(StandardCharsets.UTF_8);
                exchange.getResponseHeaders().set("Content-Type", "text/plain; charset=utf-8");
                exchange.sendResponseHeaders(404, body.length);
                try (OutputStream out = exchange.getResponseBody()) {
                    out.write(body);
                }
            } else {
                respond(exchange, "Revenant API is running. See /api/dead-letters", "text/plain");
            }
        });
        server.start();
        System.out.println("Revenant listening on http://localhost:8080");
    }

    private static void seedGraveyard() {
        ThreadLocalRandom random = ThreadLocalRandom.current();
        GRAVEYARD.add(new DeadLetter("dl-1", "orders", "order-1042",
                "{\"amount\": 59.9, \"currency\": \"USD\"", "Unexpected end of input",
                2, 2, 140, false, Instant.now(), 3));
        GRAVEYARD.add(new DeadLetter("dl-2", "payments", "pay-77",
                "{\"amount\": 120}", "Unknown field: amount (expected total)",
                1, 2, 90, false, Instant.now(), 1));
        GRAVEYARD.add(new DeadLetter("dl-3", "notifications", "ntf-9",
                "{\"to\": \"user@example.com\"}", "SMTP timeout",
                2, 2, 12_000 + random.nextInt(1_000), false, Instant.now(), 2));
    }

    private static void respond(com.sun.net.httpserver.HttpExchange exchange, String body,
                                String contentType) throws IOException {
        byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set("Content-Type", contentType);
        exchange.sendResponseHeaders(200, bytes.length);
        try (OutputStream out = exchange.getResponseBody()) {
            out.write(bytes);
        }
    }

    private static String contentType(Path file) {
        String name = file.getFileName().toString();
        if (name.endsWith(".html")) {
            return "text/html; charset=utf-8";
        }
        if (name.endsWith(".css")) {
            return "text/css; charset=utf-8";
        }
        if (name.endsWith(".js")) {
            return "text/javascript; charset=utf-8";
        }
        return "application/octet-stream";
    }

    private static String escape(String text) {
        return text.replace("\\", "\\\\").replace("\"", "\\\"");
    }
}
