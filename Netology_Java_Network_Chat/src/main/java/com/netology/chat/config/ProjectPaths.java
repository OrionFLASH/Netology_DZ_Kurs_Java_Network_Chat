package com.netology.chat.config;

import java.nio.file.Path;

/**
 * Базовый каталог проекта (каталог с {@code config.json}) и производные пути.
 */
public final class ProjectPaths {

    private final Path baseDir;

    public ProjectPaths(Path baseDir) {
        this.baseDir = baseDir.toAbsolutePath().normalize();
    }

    public Path baseDir() {
        return baseDir;
    }

    public Path configFile() {
        return baseDir.resolve("config.json");
    }

    /** Общий лог сетевого чата (режим добавления). */
    public Path socketLogFile() {
        return baseDir.resolve("file.log");
    }

    public Path logDirectory() {
        return baseDir.resolve("log");
    }
}
