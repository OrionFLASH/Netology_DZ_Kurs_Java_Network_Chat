package com.netology.chat.config;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.env.EnvironmentPostProcessor;
import org.springframework.core.env.ConfigurableEnvironment;
import org.springframework.core.env.MapPropertySource;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Подмешивает параметры из {@code config.json} в окружение Spring (низкий приоритет — профили тестов могут переопределить).
 */
public class JsonConfigEnvironmentPostProcessor implements EnvironmentPostProcessor {

    @Override
    public void postProcessEnvironment(ConfigurableEnvironment environment, SpringApplication application) {
        Path baseDir = Paths.get(System.getProperty("user.dir", ".")).toAbsolutePath().normalize();
        Path configPath = baseDir.resolve("config.json");
        if (!Files.isRegularFile(configPath)) {
            return;
        }
        try {
            ObjectMapper mapper = new ObjectMapper();
            JsonNode root = mapper.readTree(configPath.toFile());
            Map<String, Object> map = new LinkedHashMap<>();
            map.put("app.base-dir", baseDir.toString());
            if (root.has("web")) {
                map.put("server.address", root.path("web").path("host").asText("127.0.0.1"));
                map.put("server.port", root.path("web").path("port").asInt(8080));
            }
            environment.getPropertySources().addLast(new MapPropertySource("fromJsonConfig", map));
            Files.createDirectories(baseDir.resolve("log"));
            Files.createDirectories(baseDir.resolve("data"));
        } catch (IOException e) {
            throw new IllegalStateException("Не удалось загрузить config.json: " + configPath, e);
        }
    }
}
