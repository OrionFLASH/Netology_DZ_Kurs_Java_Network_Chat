package com.netology.chat.socket;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.logging.Logger;

/**
 * TCP-клиент: консольный ввод, поток приёма, выход по команде {@code /exit} (допустим также {@code exit}).
 */
public class ChatClient {

    private final String host;
    private final int port;
    private final String username;
    private final Socket socket;
    volatile boolean running;

    public ChatClient(String host, int port, String username) throws IOException {
        this(host, port, username, new Socket());
    }

    /** Для тестов: подставляется макет сокета. */
    ChatClient(String host, int port, String username, Socket socket) {
        this.host = host;
        this.port = port;
        this.username = username;
        this.socket = socket;
        this.running = false;
    }

    public boolean isRunning() {
        return running;
    }

    public void connect(Logger logger) throws IOException {
        if (!socket.isConnected()) {
            socket.connect(new InetSocketAddress(host, port));
        }
        running = true;
        logger.info("Клиент " + username + " подключен к " + host + ":" + port);
        System.out.println("Подключено к серверу " + host + ":" + port + ". Для выхода введите /exit");

        Thread receiver = new Thread(() -> receiveLoop(logger), "chat-receive");
        receiver.setDaemon(true);
        receiver.start();
    }

    private void receiveLoop(Logger logger) {
        try (InputStream in = socket.getInputStream()) {
            byte[] buf = new byte[4096];
            while (running) {
                int n = in.read(buf);
                if (n <= 0) {
                    logger.info("Соединение с сервером закрыто");
                    break;
                }
                String message = new String(buf, 0, n, StandardCharsets.UTF_8).trim();
                if (!message.isEmpty()) {
                    logger.info("Получено сообщение: " + message);
                    System.out.println("\n" + message);
                }
            }
        } catch (IOException e) {
            logger.info("Ошибка соединения при получении сообщений");
        } finally {
            disconnect(logger);
        }
    }

    public void sendMessage(String text, Logger logger) throws IOException {
        String message = text.strip();
        if (message.isEmpty()) {
            return;
        }
        if (isExitCommand(message)) {
            logger.info("Получена команда завершения от пользователя " + username);
            disconnect(logger);
            return;
        }
        String payload = username + ": " + message;
        OutputStream out = socket.getOutputStream();
        out.write(payload.getBytes(StandardCharsets.UTF_8));
        out.flush();
        logger.info("Отправлено сообщение: " + payload);
    }

    /** Команда выхода по ТЗ: {@code /exit}; {@code exit} оставлен для удобства. */
    static boolean isExitCommand(String strippedMessage) {
        String m = strippedMessage.strip();
        if (m.equalsIgnoreCase("/exit")) {
            return true;
        }
        return m.equalsIgnoreCase("exit");
    }

    public void disconnect(Logger logger) {
        if (!running) {
            return;
        }
        running = false;
        try {
            socket.shutdownInput();
        } catch (IOException ignored) {
            // намеренно игнорируем
        }
        try {
            socket.shutdownOutput();
        } catch (IOException ignored) {
            // намеренно игнорируем
        }
        try {
            socket.close();
        } catch (IOException ignored) {
            // намеренно игнорируем
        } finally {
            logger.info("Клиент " + username + " отключен");
            System.out.println("Вы вышли из чата");
        }
    }
}
