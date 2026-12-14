package iohttp;

import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.ServerSocket;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse.BodyHandlers;
import java.net.http.HttpTimeoutException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.List;

import static java.nio.charset.StandardCharsets.UTF_8;
import static java.nio.file.StandardOpenOption.APPEND;
import static java.nio.file.StandardOpenOption.CREATE;

public final class EndpointHealthChecker {
    private static final Duration TIMEOUT = Duration.ofSeconds(3);

    private EndpointHealthChecker() {
    }

    public static void checkAll(List<String> urls, Path logFile) throws IOException, InterruptedException {
        Path parent = logFile.getParent();
        if (parent != null) {
            Files.createDirectories(parent);
        }
        try (HttpClient client = HttpClient.newBuilder().connectTimeout(TIMEOUT).build();
             var writer = Files.newBufferedWriter(logFile, UTF_8, CREATE, APPEND)) {
            for (String url : urls) {
                String result = checkOne(client, url);
                writer.write(url + " -> " + result);
                writer.newLine();
            }
        }
    }

    private static String checkOne(HttpClient client, String url) throws InterruptedException {
        try {
            HttpRequest request = HttpRequest.newBuilder(URI.create(url)).timeout(TIMEOUT).GET().build();
            int status = client.send(request, BodyHandlers.discarding()).statusCode();
            return (status >= 200 && status < 300 ? "UP" : "DOWN") + " (" + status + ")";
        } catch (HttpTimeoutException e) {
            return "TIMEOUT";
        } catch (IOException | IllegalArgumentException e) {
            return "ERROR";
        }
    }

    public static void main(String[] args) throws Exception {
        Path directory = Files.createTempDirectory("http-health-");
        Path log = directory.resolve("logs/health.log");
        HttpServer server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        server.createContext("/ok", exchange -> {
            try (exchange) {
                exchange.sendResponseHeaders(200, -1);
            }
        });
        server.createContext("/fail", exchange -> {
            try (exchange) {
                exchange.sendResponseHeaders(503, -1);
            }
        });
        server.createContext("/slow", exchange -> {
            try (exchange) {
                try {
                    Thread.sleep(4000);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            }
        });
        server.start();
        try {
            int closedPort;
            try (ServerSocket socket = new ServerSocket(0)) {
                closedPort = socket.getLocalPort();
            }
            String base = "http://127.0.0.1:" + server.getAddress().getPort();
            checkAll(List.of(base + "/ok", base + "/fail", base + "/slow",
                    "http://127.0.0.1:" + closedPort + "/down"), log);
            System.out.print(Files.readString(log, UTF_8));
        } finally {
            server.stop(0);
            Files.deleteIfExists(log);
            Files.deleteIfExists(log.getParent());
            Files.deleteIfExists(directory);
        }
    }
}
