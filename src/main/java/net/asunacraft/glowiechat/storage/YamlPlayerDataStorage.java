package net.asunacraft.glowiechat.storage;

import java.io.File;
import java.io.IOException;
import java.util.UUID;

import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;

import net.asunacraft.glowiechat.GlowieChatPlugin;

public class YamlPlayerDataStorage implements PlayerDataStorage {
    private final GlowieChatPlugin plugin;
    private final File file;
    private final FileConfiguration config;

    public YamlPlayerDataStorage(GlowieChatPlugin plugin) {
        this.plugin = plugin;

        file = new File(plugin.getDataFolder(), "data.yml");
        if (!file.exists()) {
            try {
                plugin.getDataFolder().mkdirs();
                file.createNewFile();
            } catch (IOException e) {
                plugin.getLogger().warning("failed to create data.yml: " + e.getMessage());
            }
        }

        config = YamlConfiguration.loadConfiguration(file);
    }

    @Override
    public void setChatOff(UUID uuid, boolean off) {
        config.set("players." + uuid + ".chatOff", off);
    }

    @Override
    public boolean isChatOff(UUID uuid) {
        return config.getBoolean("players." + uuid + ".chatOff", false);
    }

    @Override
    public void setDeathMessagesOff(UUID uuid, boolean off) {
        config.set("players." + uuid + ".deathMessagesOff", off);
    }

    @Override
    public boolean isDeathMessagesOff(UUID uuid) {
        return config.getBoolean("players." + uuid + ".deathMessagesOff", false);
    }

    @Override
    public void save() {
        try {
            config.save(file);
        } catch (IOException e) {
            plugin.getLogger().warning("failed to save data.yml: " + e.getMessage());
        }
    }

    @Override
    public void close() {
    }
}
