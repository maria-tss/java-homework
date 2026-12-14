package iohttp;

import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse.BodyHandlers;
import java.time.Duration;

import static java.nio.charset.StandardCharsets.UTF_8;

public final class SimpleHttpFetcher {
    private SimpleHttpFetcher() {
    }

    public static String fetchText(String url, int timeoutSeconds) throws IOException, InterruptedException {
        Duration timeout = Duration.ofSeconds(timeoutSeconds);
        HttpRequest request = HttpRequest.newBuilder(URI.create(url)).timeout(timeout).GET().build();
        try (HttpClient client = HttpClient.newBuilder().connectTimeout(timeout).build()) {
            var response = client.send(request, BodyHandlers.ofString(UTF_8));
            int status = response.statusCode();
            return status >= 200 && status < 300 ? response.body() : null;
        }
    }

    public static void main(String[] args) throws Exception {
        HttpServer server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        server.createContext("/ok", exchange -> {
            try (exchange) {
                byte[] body = "Привет, HTTP!".getBytes(UTF_8);
                exchange.sendResponseHeaders(200, body.length);
                exchange.getResponseBody().write(body);
            }
        });
        server.createContext("/missing", exchange -> {
            try (exchange) {
                exchange.sendResponseHeaders(404, -1);
            }
        });
        server.start();
        try {
            String base = "http://127.0.0.1:" + server.getAddress().getPort();
            System.out.println("200 -> " + fetchText(base + "/ok", 3));
            System.out.println("404 -> " + fetchText(base + "/missing", 3));
        } finally {
            server.stop(0);
        }
    }
}
