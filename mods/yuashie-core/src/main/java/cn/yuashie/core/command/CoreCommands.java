package cn.yuashie.core.command;

import cn.yuashie.core.YuashieCore;
import cn.yuashie.core.config.CoreConfigStore;
import com.mojang.brigadier.Command;
import java.io.IOException;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.permissions.Permissions;

public final class CoreCommands {
    private CoreCommands() { }

    public static void register(CoreConfigStore config) {
        var loader = FabricLoader.getInstance();
        String version = loader.getModContainer(YuashieCore.MOD_ID).orElseThrow()
                .getMetadata().getVersion().getFriendlyString();
        String minecraft = loader.getModContainer("minecraft").orElseThrow()
                .getMetadata().getVersion().getFriendlyString();
        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> {
            String serverType = environment.includeDedicated ? "dedicated server" : "integrated server";
            dispatcher.register(Commands.literal("yuashie")
                    .then(Commands.literal("status").executes(context -> {
                        context.getSource().sendSuccess(() -> Component.literal("Yuashie Core " + version
                                + " | Minecraft " + minecraft + " | " + serverType
                                + " | " + config.current().statusMessage()), false);
                        return Command.SINGLE_SUCCESS;
                    }))
                    .then(Commands.literal("reload")
                            .requires(source -> source.permissions().hasPermission(Permissions.COMMANDS_MODERATOR))
                            .executes(context -> {
                                try {
                                    config.reload();
                                    context.getSource().sendSuccess(() -> Component.literal("Yuashie Core configuration reloaded."), true);
                                    return Command.SINGLE_SUCCESS;
                                } catch (IOException | IllegalArgumentException error) {
                                    YuashieCore.LOGGER.warn("Cannot reload yuashie_core.properties; keeping previous settings", error);
                                    context.getSource().sendFailure(Component.literal("Configuration reload failed. Previous settings remain active; check the server log."));
                                    return 0;
                                }
                            })));
        });
    }
}
