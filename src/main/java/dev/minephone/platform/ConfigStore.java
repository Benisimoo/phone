package dev.minephone.platform;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import dev.minephone.core.PhoneData;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import net.fabricmc.loader.api.FabricLoader;

final class ConfigStore {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static PhoneData data;

    private static Path file() {
        return FabricLoader.getInstance().getConfigDir().resolve("minephone.json");
    }

    static PhoneData get() {
        if (data != null) return data;
        try {
            if (Files.exists(file())) {
                data = GSON.fromJson(Files.readString(file(), StandardCharsets.UTF_8), PhoneData.class);
            }
        } catch (Exception e) {
            System.err.println("[MinePhone] Could not read settings, keeping a backup: " + e);
            try {
                Files.copy(file(), file().resolveSibling("minephone.json.bak"), StandardCopyOption.REPLACE_EXISTING);
            } catch (IOException backupError) {
                System.err.println("[MinePhone] Backup failed: " + backupError);
            }
        }
        data = data == null ? new PhoneData() : data.sanitized();
        return data;
    }

    static void save() {
        try {
            Path temp = file().resolveSibling("minephone.json.tmp");
            Files.writeString(temp, GSON.toJson(data), StandardCharsets.UTF_8);
            Files.move(temp, file(), StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            System.err.println("[MinePhone] Could not save: " + e);
        }
    }
}
