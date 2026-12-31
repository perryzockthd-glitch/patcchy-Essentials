package de.patcchy.essentials;

import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;
import java.nio.file.*;
import java.util.*;

public class Config {
    public boolean maze = true, totem = true, itemScale = true, oldAttack = true, blockOutline = true, killFx = true;
    public float mazeHue = 280, mazeSat = 1, mazeRadius = 2.5f, mazeStyle = 0;
    public float totemHue = 45, totemSat = 1, outlineHue = 180, outlineSat = 1, outlineSeconds = 3, outlineWidth = 3;
    public boolean hud = true, hudFps = true, hudPing = true, hudCoords, hudTotems = true, hudArmor = true, hudRight, popCounter = true;
    public boolean maceOnly = true, maceSound = true, killSound = true;
    public boolean totemParticles = true, totemOutline = true;
    public float guiScale = 1, groundScale = 1;
    public Map<String, Float> guiItems = new HashMap<>(), groundItems = new HashMap<>();
    public boolean noDip = true, swingWhileUsing = true;
    public float blockHue = 0, blockSat = 1, blockWidth = 3, blockAlpha = 1;
    public float killHue = 210, killSat = 0.8f, killStyle = 0;

    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("patcchy-essentials.json");
    public static Config get = load();

    private static Config load() {
        try {
            Config c = new GsonBuilder().create().fromJson(Files.readString(FILE), Config.class);
            if (c != null) return c;
        } catch (Exception ignored) {}
        return new Config();
    }

    public static void save() {
        try { Files.writeString(FILE, new GsonBuilder().setPrettyPrinting().create().toJson(get)); }
        catch (Exception e) { e.printStackTrace(); }
    }

    public static int rgb(float hue, float sat) {
        if (hue < 0) hue = System.currentTimeMillis() % 3000 / 3000f * 360; // Regenbogen
        return java.awt.Color.HSBtoRGB(hue / 360f, sat, 1f) & 0xFFFFFF;
    }
}
