package com.example.SecurityPages;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.Map;

public class SecurityDemoServer {

    private static final Map<Integer, String> OWNER =
            Map.of(1, "alice", 2, "alice", 3, "bob");

    private static final Map<Integer, String> ITEM =
            Map.of(1, "Laptop", 2, "Mouse", 3, "Secret Gift");

    public static void main(String[] args) throws IOException {

        int port = args.length > 0
                ? Integer.parseInt(args[0])
                : 8086;

        HttpServer server = HttpServer.create(
                new InetSocketAddress("127.0.0.1", port), 0);

        // Both search endpoints now use secure HTML encoding.
        server.createContext("/search",
                ex -> search(ex, true));

        server.createContext("/safe-search",
                ex -> search(ex, true));

        // Both order endpoints now enforce ownership authorization.
        server.createContext("/api/orders/",
                ex -> order(ex, true));

        server.createContext("/api/safe/orders/",
                ex -> order(ex, true));

        server.start();

        System.out.println(
                "Security demo on http://127.0.0.1:"
                + port + " (Ctrl+C to stop)");
    }

    // Secure reflected XSS prevention.
    private static void search(
            HttpExchange ex, boolean safe) throws IOException {

        String q = queryParam(ex, "q");

        // Escape all untrusted HTML input.
        String shown = escapeHtml(q);

        // Security response headers.
        ex.getResponseHeaders().set(
                "Content-Security-Policy", "default-src 'self'");

        ex.getResponseHeaders().set(
                "X-Content-Type-Options", "nosniff");

        ex.getResponseHeaders().set(
                "X-Frame-Options", "DENY");

        String html =
                "<html><head><title>Search</title></head>"
                + "<body><h1>Results for: "
                + shown
                + "</h1></body></html>";

        send(ex, 200, "text/html; charset=utf-8", html);
    }

    // Secure Broken Access Control prevention.
    private static void order(
            HttpExchange ex, boolean safe) throws IOException {

        String path = ex.getRequestURI().getPath();

        int id;

        try {
            id = Integer.parseInt(
                    path.substring(path.lastIndexOf('/') + 1));

        } catch (NumberFormatException e) {

            send(ex, 400, "application/json",
                    "{\"error\":\"invalid id\"}");

            return;
        }

        String user =
                ex.getRequestHeaders().getFirst("X-User");

        // Reject requests without identity.
        if (user == null || user.isBlank()) {

            send(ex, 401, "application/json",
                    "{\"error\":\"authentication required\"}");

            return;
        }

        // Check whether the order exists.
        if (!OWNER.containsKey(id)) {

            send(ex, 404, "application/json",
                    "{\"error\":\"not found\"}");

            return;
        }

        // Verify order ownership.
        if (!OWNER.get(id).equals(user)) {

            send(ex, 403, "application/json",
                    "{\"error\":\"forbidden\"}");

            return;
        }

        // Authorized user can access their own order.
        send(ex, 200, "application/json",
                "{\"id\":" + id
                + ",\"owner\":\"" + OWNER.get(id)
                + "\",\"item\":\"" + ITEM.get(id) + "\"}");
    }

    private static String queryParam(
            HttpExchange ex, String name) {

        String raw = ex.getRequestURI().getRawQuery();

        if (raw == null) {
            return "";
        }

        for (String pair : raw.split("&")) {

            int eq = pair.indexOf('=');

            String key = eq < 0
                    ? pair
                    : pair.substring(0, eq);

            if (key.equals(name)) {

                return eq < 0
                        ? ""
                        : URLDecoder.decode(
                                pair.substring(eq + 1),
                                StandardCharsets.UTF_8);
            }
        }

        return "";
    }

    // Encode HTML special characters to prevent reflected XSS.
    private static String escapeHtml(String s) {

        return s.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;")
                .replace("'", "&#39;");
    }

    private static void send(
            HttpExchange ex,
            int status,
            String type,
            String body) throws IOException {

        byte[] bytes =
                body.getBytes(StandardCharsets.UTF_8);

        ex.getResponseHeaders().set("Content-Type", type);

        ex.sendResponseHeaders(status, bytes.length);

        try (OutputStream out = ex.getResponseBody()) {
            out.write(bytes);
        }
    }
}
