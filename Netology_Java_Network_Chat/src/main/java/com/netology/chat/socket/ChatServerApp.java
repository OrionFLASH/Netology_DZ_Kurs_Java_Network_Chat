package com.netology.chat.socket;

import com.netology.chat.config.AppConfigLoader;
import com.netology.chat.config.ProjectPaths;

import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.logging.Logger;

/** Точка входа TCP-сервера. */
public final class ChatServerApp {

    private ChatServerApp() {
    }

    public static void main(String[] args) throws Exception {
        Path baseDir = Paths.get("").toAbsolutePath().normalize();
        ProjectPaths paths = new ProjectPaths(baseDir);
        AppConfigLoader.RootConfig cfg = AppConfigLoader.load(paths.configFile());
        Logger logger = SocketChatLogger.getFileLogger("com.netology.chat.socket.server", paths.socketLogFile());
        var nc = cfg.networkChat();
        ChatServer server = new ChatServer(nc.host(), nc.port(), logger);
        server.start();
    }
}
