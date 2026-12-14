package iohttp;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.net.InetSocketAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.concurrent.FutureTask;

import static java.nio.charset.StandardCharsets.UTF_8;

public final class TcpPingClient {
    private TcpPingClient() {
    }

    public static String sendAndReceive(String host, int port, String message, int timeoutMs)
            throws IOException {
        try (Socket socket = new Socket()) {
            socket.connect(new InetSocketAddress(host, port), timeoutMs);
            socket.setSoTimeout(timeoutMs);
            var reader = new BufferedReader(new InputStreamReader(socket.getInputStream(), UTF_8));
            var writer = new BufferedWriter(new OutputStreamWriter(socket.getOutputStream(), UTF_8));
            writer.write(message);
            writer.write('\n');
            writer.flush();
            return reader.readLine();
        }
    }

    public static void main(String[] args) throws Exception {
        try (ServerSocket server = new ServerSocket()) {
            server.bind(new InetSocketAddress("127.0.0.1", 0));
            server.setSoTimeout(2000);
            FutureTask<Void> reply = new FutureTask<>(() -> {
                try (Socket socket = server.accept()) {
                    socket.setSoTimeout(2000);
                    var reader = new BufferedReader(new InputStreamReader(socket.getInputStream(), UTF_8));
                    var writer = new BufferedWriter(new OutputStreamWriter(socket.getOutputStream(), UTF_8));
                    writer.write("PONG: " + reader.readLine() + "\n");
                    writer.flush();
                }
                return null;
            });
            Thread.ofVirtual().start(reply);
            System.out.println(sendAndReceive("127.0.0.1", server.getLocalPort(), "PING", 2000));
            reply.get();
        }
    }
}
