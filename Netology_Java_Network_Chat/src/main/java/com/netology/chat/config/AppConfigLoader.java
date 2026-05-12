package com.netology.chat.config;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.nio.file.Path;

/**
 * Загрузка параметров из {@code config.json} в корне рабочего каталога приложения.
 */
public final class AppConfigLoader {

    private AppConfigLoader() {
    }

    public static RootConfig load(Path configPath) throws IOException {
        ObjectMapper mapper = new ObjectMapper();
        return mapper.readValue(configPath.toFile(), RootConfig.class);
    }

    public record RootConfig(WebSettings web, @JsonProperty("network_chat") NetworkChatSettings networkChat) {
    }

    public record WebSettings(String host, int port) {
    }

    public record NetworkChatSettings(String host, int port) {
    }
}
