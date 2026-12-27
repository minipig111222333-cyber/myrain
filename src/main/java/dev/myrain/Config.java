package dev.myrain;

import com.google.gson.Gson;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class Config {
    public boolean rain = true;
    public boolean rainSound = true;
    public boolean thunder = false;

    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("myrain.json");
    private static final Gson GSON = new Gson();
    public static Config INSTANCE = load();

    private static Config load() {
        try {
            Config c = GSON.fromJson(Files.readString(FILE), Config.class);
            if (c != null) return c;
        } catch (IOException | RuntimeException ignored) {
            // файла ещё нет или он сломан: берём настройки по умолчанию
        }
        return new Config();
    }

    public void save() {
        try {
            Files.writeString(FILE, GSON.toJson(this));
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
