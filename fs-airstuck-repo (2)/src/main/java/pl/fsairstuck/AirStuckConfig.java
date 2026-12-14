package pl.fsairstuck;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import java.nio.file.Files;
import java.nio.file.Path;
import net.fabricmc.loader.api.FabricLoader;

public class AirStuckConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("fs-airstuck.json");

    public boolean noFall = true;
    public boolean keepMomentum = false;
    public boolean hud = true;

    public static AirStuckConfig INSTANCE = load();

    private static AirStuckConfig load() {
        try {
            if (Files.exists(FILE)) {
                AirStuckConfig c = GSON.fromJson(Files.readString(FILE), AirStuckConfig.class);
                if (c != null) return c;
            }
        } catch (Exception ignored) { }
        return new AirStuckConfig();
    }

    public static void save() {
        try {
            Files.writeString(FILE, GSON.toJson(INSTANCE));
        } catch (Exception ignored) { }
    }
}
