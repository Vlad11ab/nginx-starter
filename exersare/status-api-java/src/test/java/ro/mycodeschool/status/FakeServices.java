package ro.mycodeschool.status;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;

final class FakeServices {

    private final HttpServer server;

    FakeServices() {
        try {
            server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        } catch (IOException exception) {
            throw new UncheckedIOException(exception);
        }
        server.createContext("/greeting/health/ready", exchange -> reply(exchange, 200, "{\"status\":\"UP\"}"));
        server.createContext("/greeting/hello", exchange ->
                reply(exchange, 200, "{\"message\":\"Hello, status!\",\"instance\":\"greeting-fake\"}"));
        server.createContext("/notes/health/ready", exchange -> reply(exchange, 200, "{\"status\":\"UP\"}"));
        server.createContext("/broken/health/ready", exchange -> reply(exchange, 503, "{\"status\":\"DOWN\"}"));
        server.start();
    }

    String url(String path) {
        return "http://127.0.0.1:" + server.getAddress().getPort() + path;
    }

    static String closedPortUrl() {
        try {
            HttpServer closed = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
            closed.start();
            int port = closed.getAddress().getPort();
            closed.stop(0);
            return "http://127.0.0.1:" + port;
        } catch (IOException exception) {
            throw new UncheckedIOException(exception);
        }
    }

    private static void reply(HttpExchange exchange, int status, String body) throws IOException {
        byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().add("Content-Type", "application/json");
        exchange.sendResponseHeaders(status, bytes.length);
        exchange.getResponseBody().write(bytes);
        exchange.close();
    }
}
