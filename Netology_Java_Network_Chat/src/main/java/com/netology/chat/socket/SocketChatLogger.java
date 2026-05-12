package com.netology.chat.socket;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.logging.FileHandler;
import java.util.logging.Formatter;
import java.util.logging.Handler;
import java.util.logging.Level;
import java.util.logging.LogRecord;
import java.util.logging.Logger;

/**
 * Единый файловый логгер для TCP-клиента и сервера (дозапись в {@code file.log}).
 */
public final class SocketChatLogger {

    private static final Map<String, Logger> CACHE = new ConcurrentHashMap<>();
    private static final DateTimeFormatter TS = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private SocketChatLogger() {
    }

    /**
     * Возвращает именованный логгер с одним {@link FileHandler} на имя (без дублирования хендлеров).
     */
    public static Logger getFileLogger(String loggerName, Path logFile) throws IOException {
        return CACHE.computeIfAbsent(loggerName, name -> createLogger(name, logFile));
    }

    private static Logger createLogger(String loggerName, Path logFile) {
        Logger logger = Logger.getLogger(loggerName);
        logger.setUseParentHandlers(false);
        logger.setLevel(Level.INFO);
        try {
            FileHandler handler = new FileHandler(logFile.toString(), true);
            handler.setEncoding(StandardCharsets.UTF_8.name());
            handler.setFormatter(new Formatter() {
                @Override
                public String format(LogRecord record) {
                    String time = LocalDateTime.now().format(TS);
                    String def = record.getSourceMethodName() != null ? record.getSourceMethodName() : "log";
                    return time + " - [" + record.getLevel().getName() + "] - " + record.getMessage()
                            + " [class: " + record.getLoggerName() + " | def: " + def + "]\n";
                }
            });
            logger.addHandler(handler);
        } catch (IOException e) {
            throw new IllegalStateException("Не удалось открыть лог-файл: " + logFile, e);
        }
        return logger;
    }

    /** Для тестов: сброс кэша и закрытие хендлеров. */
    public static void resetForTests() {
        for (Logger lg : CACHE.values()) {
            for (Handler h : lg.getHandlers()) {
                h.close();
            }
        }
        CACHE.clear();
    }
}
