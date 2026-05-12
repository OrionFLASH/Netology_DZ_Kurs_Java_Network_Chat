package com.netology.chat.socket;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.net.Socket;
import java.net.SocketAddress;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.logging.Logger;

import static org.assertj.core.api.Assertions.assertThat;

class ChatClientSocketTest {

    @AfterEach
    void tearDown() {
        SocketChatLogger.resetForTests();
    }

    /** Тестовый сокет без реальной сети. */
    private static final class FakeSocket extends Socket {
        private final ByteArrayOutputStream outStream = new ByteArrayOutputStream();
        private volatile boolean connected;
        private volatile boolean closed;

        void setConnected(boolean value) {
            this.connected = value;
        }

        @Override
        public void connect(SocketAddress endpoint) {
            connected = true;
        }

        @Override
        public void connect(SocketAddress endpoint, int timeout) {
            connected = true;
        }

        @Override
        public boolean isConnected() {
            return connected;
        }

        @Override
        public OutputStream getOutputStream() {
            return outStream;
        }

        String writtenUtf8() {
            return outStream.toString(StandardCharsets.UTF_8);
        }

        @Override
        public synchronized void close() {
            closed = true;
        }

        @Override
        public void shutdownInput() {
            // тестовый заглушка
        }

        @Override
        public void shutdownOutput() {
            // тестовый заглушка
        }

        boolean wasClosed() {
            return closed;
        }
    }

    @Test
    void loggerUsesConfiguredFile(@TempDir Path temp) throws IOException {
        Path logFile = temp.resolve("file.log");
        Logger lg = SocketChatLogger.getFileLogger("tests.socket.logger", logFile);
        lg.info("probe");
        String content = Files.readString(logFile);
        assertThat(content).contains("probe");
        assertThat(content).contains("[INFO]");
    }

    @Test
    void exitCommandStopsClient() throws IOException {
        FakeSocket fake = new FakeSocket();
        fake.setConnected(true);
        ChatClient client = new ChatClient("127.0.0.1", 5050, "Tester", fake);
        client.running = true;

        Logger log = Logger.getLogger("tests.socket.client");
        log.setUseParentHandlers(false);

        client.sendMessage("/exit", log);

        assertThat(client.isRunning()).isFalse();
        assertThat(fake.wasClosed()).isTrue();
    }

    @Test
    void legacyExitCommandStopsClient() throws IOException {
        FakeSocket fake = new FakeSocket();
        fake.setConnected(true);
        ChatClient client = new ChatClient("127.0.0.1", 5050, "Tester", fake);
        client.running = true;
        Logger log = Logger.getLogger("tests.socket.client.exit2");
        log.setUseParentHandlers(false);
        client.sendMessage("exit", log);
        assertThat(client.isRunning()).isFalse();
    }

    @Test
    void isExitCommandRecognizesSlashExitAndExit() {
        assertThat(ChatClient.isExitCommand("/exit")).isTrue();
        assertThat(ChatClient.isExitCommand("  /EXIT  ")).isTrue();
        assertThat(ChatClient.isExitCommand("exit")).isTrue();
        assertThat(ChatClient.isExitCommand("привет")).isFalse();
    }

    @Test
    void clientSendsFormattedMessage() throws Exception {
        FakeSocket fake = new FakeSocket();
        fake.setConnected(true);
        ChatClient client = new ChatClient("127.0.0.1", 5050, "Tester", fake);
        client.running = true;

        Logger log = Logger.getLogger("tests.socket.client2");
        log.setUseParentHandlers(false);

        client.sendMessage("Привет", log);

        assertThat(fake.writtenUtf8()).isEqualTo("Tester: Привет");
    }
}
