package com.netology.chat.socket;

import com.netology.chat.config.AppConfigLoader;
import com.netology.chat.config.ProjectPaths;

import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Scanner;
import java.util.logging.Logger;

/** Точка входа TCP-клиента. */
public final class ChatClientApp {

    private ChatClientApp() {
    }

    public static void main(String[] args) throws Exception {
        Path baseDir = Paths.get("").toAbsolutePath().normalize();
        ProjectPaths paths = new ProjectPaths(baseDir);
        AppConfigLoader.RootConfig cfg = AppConfigLoader.load(paths.configFile());
        Logger logger = SocketChatLogger.getFileLogger("com.netology.chat.socket.client", paths.socketLogFile());
        var nc = cfg.networkChat();

        try (Scanner scanner = new Scanner(System.in, java.nio.charset.StandardCharsets.UTF_8)) {
            System.out.print("Введите имя пользователя: ");
            String username = scanner.nextLine().strip();
            if (username.isEmpty()) {
                username = "User";
            }
            ChatClient client = new ChatClient(nc.host(), nc.port(), username);
            client.connect(logger);
            while (client.isRunning()) {
                System.out.print("> ");
                if (!scanner.hasNextLine()) {
                    break;
                }
                String line = scanner.nextLine();
                client.sendMessage(line, logger);
            }
        }
    }
}
