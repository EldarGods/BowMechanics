package net.eldargods.bowmechanics.config;

import net.eldargods.slimesapi.api.config.v1.SlimesConfigAPI;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static net.eldargods.bowmechanics.BowMechanics.*;

public class ConfigLoader {

    public static void init() {

    }

    public static void initClient() {
        SlimesConfigAPI.registerConfig(ClientConfig.class);
    }

    public static void initDatapack(boolean started) {
        ServerLifecycleEvents.END_DATA_PACK_RELOAD.register(((server, resourceManager, success) -> {
            if (started) {
                ConfigLoader.init();
            }
        }));
        LOGGER.info("[{}] Config Loaded.", MOD_NAME);
    }

    public static String getFile(String file) {
        Path folder = FabricLoader.getInstance().getConfigDir().resolve(MOD_ID);

        try {
            Files.createDirectories(folder);
        } catch (IOException e) {
            e.printStackTrace();
        }

        return folder.resolve(file).toString();
    }

    public static String getNestedFile(String file, String folder) {
        Path cfg = FabricLoader.getInstance().getConfigDir();
        Path configFolder = cfg.resolve(MOD_ID);
        Path nestedFolder = configFolder.resolve(folder);

        try {
            Files.createDirectories(nestedFolder);
        } catch (IOException e) {
            e.printStackTrace();
        }

        return nestedFolder.resolve(file).toString();
    }
}
