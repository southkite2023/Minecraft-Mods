package cn.yuashie.core.config;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.Properties;

/** Small, immutable configuration shared by integrated and dedicated servers. */
public record CoreConfig(String statusMessage) {
    public static final CoreConfig DEFAULT = new CoreConfig("Ready");

    public CoreConfig {
        statusMessage = statusMessage.strip();
        if (statusMessage.isEmpty() || statusMessage.codePointCount(0, statusMessage.length()) > 120
                || statusMessage.codePoints().anyMatch(Character::isISOControl)) {
            throw new IllegalArgumentException("status-message must contain 1–120 characters on one line");
        }
    }

    public static CoreConfig load(Path file) throws IOException {
        if (Files.notExists(file)) {
            Files.createDirectories(file.toAbsolutePath().getParent());
            Files.writeString(file, "# Yuashie Core: message shown by /yuashie status\nstatus-message=Ready\n",
                    StandardCharsets.UTF_8, StandardOpenOption.CREATE_NEW);
        }
        var properties = new Properties();
        try (var reader = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
            properties.load(reader);
        }
        return new CoreConfig(properties.getProperty("status-message", DEFAULT.statusMessage()));
    }
}
