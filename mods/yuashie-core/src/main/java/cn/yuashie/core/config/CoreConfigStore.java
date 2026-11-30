package cn.yuashie.core.config;

import java.io.IOException;
import java.nio.file.Path;

/** A failed reload leaves the last valid configuration active. */
public final class CoreConfigStore {
    private final Path file;
    private volatile CoreConfig current = CoreConfig.DEFAULT;

    public CoreConfigStore(Path file) {
        this.file = file;
    }

    public CoreConfig current() {
        return current;
    }

    public void reload() throws IOException {
        CoreConfig next = CoreConfig.load(file);
        current = next;
    }
}
