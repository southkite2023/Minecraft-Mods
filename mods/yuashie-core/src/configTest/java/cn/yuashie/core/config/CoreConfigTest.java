package cn.yuashie.core.config;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;

/** Executable configuration regression checks without a test-library dependency. */
public final class CoreConfigTest {
    public static void main(String[] args) throws IOException {
        Path directory = Files.createTempDirectory("yuashie-config-test-");
        try {
            Path file = directory.resolve("nested/yuashie_core.properties");
            var store = new CoreConfigStore(file);
            store.reload();
            assert store.current().equals(CoreConfig.DEFAULT) : "Missing config should create defaults";
            Files.writeString(file, "# Preserve this comment\nstatus-message=测试服务器\nfuture-key=keep\n");
            store.reload();
            assert store.current().statusMessage().equals("测试服务器") : "UTF-8 values must load";
            assert Files.readString(file).contains("future-key=keep") : "Loading must not rewrite an existing config";

            for (String invalid : new String[] {"", "x".repeat(121), "two\\nlines", "\\uZZZZ"}) {
                String content = "status-message=" + invalid + "\n";
                Files.writeString(file, content);
                try {
                    store.reload();
                    throw new AssertionError("Invalid configuration accepted");
                } catch (IllegalArgumentException expected) {
                    assert store.current().statusMessage().equals("测试服务器") : "Failed reload changed active settings";
                    assert Files.readString(file).equals(content) : "Failed reload overwrote the user's file";
                }
            }
            Files.delete(file);
            Files.createDirectory(file);
            try {
                store.reload();
                throw new AssertionError("Unreadable configuration accepted");
            } catch (IOException expected) {
                assert store.current().statusMessage().equals("测试服务器") : "I/O failure changed active settings";
            }
            System.out.println("Core configuration checks passed.");
        } finally {
            try (var paths = Files.walk(directory)) {
                for (Path path : paths.sorted(Comparator.reverseOrder()).toList()) {
                    Files.delete(path);
                }
            }
        }
    }
}
