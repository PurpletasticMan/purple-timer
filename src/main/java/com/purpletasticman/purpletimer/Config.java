package com.purpletasticman.purpletimer;

import com.google.gson.Gson;
import net.fabricmc.loader.api.FabricLoader;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

public class Config {
    public static final int DEFAULT_COLOR = 0xA652FF;
    public static final List<String> NAMES = List.of("black", "dark_blue", "dark_green", "dark_aqua", "dark_red",
            "dark_purple", "gold", "gray", "dark_gray", "blue", "green", "aqua", "red", "light_purple", "yellow", "white");
    public static final int[] COLORS = {0x000000, 0x0000AA, 0x00AA00, 0x00AAAA, 0xAA0000, 0xAA00AA, 0xFFAA00,
            0xAAAAAA, 0x555555, 0x5555FF, 0x55FF55, 0x55FFFF, 0xFF5555, 0xFF55FF, 0xFFFF55, 0xFFFFFF};

    public int color = DEFAULT_COLOR;
    public String nickname = "";

    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("purpletimer.json");
    public static Config INSTANCE = load();

    private static Config load() {
        try {
            Config config = new Gson().fromJson(Files.readString(FILE), Config.class);
            return config == null ? new Config() : config;
        } catch (Exception e) {
            return new Config();
        }
    }

    public void save() {
        try {
            Files.writeString(FILE, new Gson().toJson(this));
        } catch (Exception e) {
            System.err.println("Purple Timer could not save settings: " + e);
        }
    }

    /** Accepts #RRGGBB, RRGGBB or a Minecraft colour name. Returns -1 if invalid. */
    public static int parse(String text) {
        String s = text.trim().toLowerCase().replace(' ', '_');
        int named = NAMES.indexOf(s);
        if (named >= 0) return COLORS[named];
        if (s.startsWith("#")) s = s.substring(1);
        return s.matches("[0-9a-f]{6}") ? Integer.parseInt(s, 16) : -1;
    }

    public int main() {
        return 0xFF000000 | color;
    }

    public int dark() {
        if (color == DEFAULT_COLOR) return 0xFF8E1CFF;
        int r = (color >> 16 & 255) * 7 / 10, g = (color >> 8 & 255) * 7 / 10, b = (color & 255) * 7 / 10;
        return 0xFF000000 | r << 16 | g << 8 | b;
    }

    public int textColor() {
        int light = (color >> 16 & 255) * 3 + (color >> 8 & 255) * 6 + (color & 255);
        return light > 900 ? 0xFF000000 : 0xFFFFFFFF;
    }
}
