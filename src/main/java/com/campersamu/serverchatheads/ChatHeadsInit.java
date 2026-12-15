package com.campersamu.serverchatheads;

import com.mojang.authlib.GameProfile;
import eu.pb4.placeholders.api.PlaceholderContext;
import eu.pb4.placeholders.api.PlaceholderResult;
import eu.pb4.placeholders.api.Placeholders;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.objects.PlayerSprite;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.component.ResolvableProfile;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

public class ChatHeadsInit implements ModInitializer {
    //region Constants
    public static final String MODID = "serverchatheads", PLAYER = "player", MODIFY_DISPLAY_NAME = "modifyDisplayName";
    public static final Logger LOGGER = LoggerFactory.getLogger(MODID);
    public static final Component DEFAULT_HEAD = Component.object(new PlayerSprite(ResolvableProfile.Static.EMPTY, true));
    public static final Path CONFIG_PATH = FabricLoader.getInstance().getConfigDir().resolve(ChatHeadsInit.MODID.concat(".prop"));
    public static final Properties CONFIG = new Properties();
    //endregion


    @Override
    public void onInitialize() {
        loadConfig();
        Placeholders.register(Identifier.fromNamespaceAndPath(MODID, PLAYER), (ctx, arg) -> {
            if (ctx.gameProfile() == null) return PlaceholderResult.value(DEFAULT_HEAD);
            if (arg == null || arg.isEmpty()) return PlaceholderResult.value(createHead(ctx));
            final var profileResolver = ctx.server().services().profileResolver();
            final var playerProfile = profileResolver.fetchByName(arg);
            return playerProfile.map(gameProfile -> PlaceholderResult.value(createHead(gameProfile)))
                    .orElseGet(() -> PlaceholderResult.value(DEFAULT_HEAD));
        });

        ServerLifecycleEvents.END_DATA_PACK_RELOAD.register((server, resourceManager, success) -> loadConfig());
    }

    public static Component createHead(GameProfile gameProfile) {
        return Component.object(new PlayerSprite(ResolvableProfile.createResolved(gameProfile), true));
    }

    public static Component createHead(PlaceholderContext ctx) {
        return createHead(ctx.gameProfile());
    }

    private static void loadConfig() {
        try {
            CONFIG.load(Files.newInputStream(CONFIG_PATH));
        } catch (IOException ignored) {
            createConfig();
        }
    }

    private static void createConfig() {
        try (final OutputStream out = Files.newOutputStream(CONFIG_PATH)) {
            CONFIG.put(MODIFY_DISPLAY_NAME, String.valueOf(true));
            CONFIG.store(out, "Controls wether the head of the player appears in places where the display name is obtained, like the chat");
        } catch (IOException e) {
            LOGGER.error("Could not create config:", e);
        }
    }

    public static boolean shouldModifyDisplayName() {
        return Boolean.parseBoolean(CONFIG.getOrDefault(MODIFY_DISPLAY_NAME, true).toString());
    }
}
