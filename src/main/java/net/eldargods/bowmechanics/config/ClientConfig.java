package net.eldargods.bowmechanics.config;

import net.eldargods.slimesapi.config.Comment;
import net.eldargods.slimesapi.config.SlimesConfig;

public class ClientConfig {

    @SlimesConfig
    public static ClientConfig INSTANCE;

    public static String getFile() { return ConfigLoader.getFile("bow-mechanics.json5"); }

    @Comment("Set FOV Multiplier for aiming")
    public double fovMultiplier = 0.6;
}
