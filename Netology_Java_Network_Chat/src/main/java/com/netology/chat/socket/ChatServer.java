package com.netology.chat.socket;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Logger;

/**
 * TCP-сервер учебного чата: приём сообщений и рассылка всем, кроме отправителя.
 */
public class ChatServer {

    private final String host;
    private final int port;
    private final Logger logger;
    private final ServerSocket serverSocket;
    private final List<Socket> clients = new ArrayList<>();

    public ChatServer(String host, int port, Logger logger) throws IOException {
        this.host = host;
        this.port = port;
        this.logger = logger;
        this.serverSocket = new ServerSocket();
    }

    public void start() throws IOException {
        serverSocket.bind(new InetSocketAddress(host, port));
        serverSocket.setReuseAddress(true);
        logger.info("Сервер запущен на " + host + ":" + port);
        System.out.println("Сервер запущен на " + host + ":" + port);

        while (true) {
            Socket clientSocket = serverSocket.accept();
            synchronized (clients) {
                clients.add(clientSocket);
            }
            var remote = clientSocket.getRemoteSocketAddress();
            logger.info("Подключен клиент: " + remote);
            Thread t = new Thread(() -> handleClient(clientSocket), "chat-client-" + remote);
            t.setDaemon(true);
            t.start();
        }
    }

    private void handleClient(Socket clientSocket) {
        var addr = clientSocket.getRemoteSocketAddress();
        try (InputStream in = clientSocket.getInputStream()) {
            byte[] buf = new byte[4096];
            while (true) {
                int n = in.read(buf);
                if (n <= 0) {
                    break;
                }
                String message = new String(buf, 0, n, StandardCharsets.UTF_8).trim();
                if (message.isEmpty()) {
                    continue;
                }
                logger.info("Получено сообщение от " + addr + " -> " + message);
                broadcast(message, clientSocket);
            }
        } catch (IOException e) {
            logger.info("Разрыв соединения с клиентом: " + addr);
        } finally {
            disconnectClient(clientSocket, String.valueOf(addr));
        }
    }

    private void broadcast(String message, Socket sender) {
        byte[] encoded = message.getBytes(StandardCharsets.UTF_8);
        List<Socket> snapshot;
        synchronized (clients) {
            snapshot = new ArrayList<>(clients);
        }
        for (Socket client : snapshot) {
            if (client == sender) {
                continue;
            }
            try {
                OutputStream out = client.getOutputStream();
                out.write(encoded);
                out.flush();
                logger.info("Сообщение отправлено клиенту");
            } catch (IOException e) {
                disconnectClient(client, "unknown");
            }
        }
    }

    private void disconnectClient(Socket clientSocket, String label) {
        synchronized (clients) {
            clients.remove(clientSocket);
        }
        try {
            clientSocket.close();
        } catch (IOException ignored) {
            // намеренно игнорируем
        } finally {
            logger.info("Клиент отключен: " + label);
        }
    }
}
