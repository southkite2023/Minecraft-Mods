package cn.yuashie.core;

import cn.yuashie.core.command.CoreCommands;
import cn.yuashie.core.config.CoreConfigStore;
import java.io.IOException;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.loader.api.FabricLoader;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** Common entry point. Keep client-only classes out of this source set. */
public final class YuashieCore implements ModInitializer {
    public static final String MOD_ID = "yuashie_core";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    @Override
    public void onInitialize() {
        var config = new CoreConfigStore(FabricLoader.getInstance().getConfigDir().resolve("yuashie_core.properties"));
        try {
            config.reload();
        } catch (IOException | IllegalArgumentException error) {
            LOGGER.warn("Cannot load yuashie_core.properties; using defaults without replacing the file", error);
        }
        CoreCommands.register(config);
        LOGGER.info("Yuashie Core initialized.");
    }
}
