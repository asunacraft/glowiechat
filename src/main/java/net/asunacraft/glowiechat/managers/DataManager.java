package net.asunacraft.glowiechat.managers;

import java.util.UUID;

import net.asunacraft.glowiechat.GlowieChatPlugin;
import net.asunacraft.glowiechat.storage.PlayerDataStorage;
import net.asunacraft.glowiechat.storage.SqlitePlayerDataStorage;
import net.asunacraft.glowiechat.storage.YamlPlayerDataStorage;

public class DataManager {
    private final PlayerDataStorage storage;

    public DataManager(GlowieChatPlugin plugin) {
        String type = plugin.getConfig().getString("storage.type", "yaml");

        if ("sqlite".equalsIgnoreCase(type)) {
            SqlitePlayerDataStorage sqlite = new SqlitePlayerDataStorage(plugin);
            if (sqlite.isAvailable()) {
                storage = sqlite;
            } else {
                plugin.getLogger().warning("SQLite unavailable, falling back to YAML storage.");
                storage = new YamlPlayerDataStorage(plugin);
            }
        } else {
            storage = new YamlPlayerDataStorage(plugin);
        }
    }

    public void setChatOff(UUID uuid, boolean off) {
        storage.setChatOff(uuid, off);
    }

    public boolean isChatOff(UUID uuid) {
        return storage.isChatOff(uuid);
    }

    public void setDeathMessagesOff(UUID uuid, boolean off) {
        storage.setDeathMessagesOff(uuid, off);
    }

    public boolean isDeathMessagesOff(UUID uuid) {
        return storage.isDeathMessagesOff(uuid);
    }

    public void save() {
        storage.save();
    }

    public void close() {
        storage.close();
    }
}
