package net.asunacraft.glowiechat;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

import org.bukkit.command.PluginCommand;
import org.bukkit.plugin.java.JavaPlugin;

import net.asunacraft.glowiechat.commands.AnnounceCommand;
import net.asunacraft.glowiechat.commands.MsgCommand;
import net.asunacraft.glowiechat.commands.ReloadCommand;
import net.asunacraft.glowiechat.commands.ReplyCommand;
import net.asunacraft.glowiechat.commands.ToggleChatCommand;
import net.asunacraft.glowiechat.commands.ToggleDeathMessagesCommand;
import net.asunacraft.glowiechat.listeners.ChatListener;
import net.asunacraft.glowiechat.listeners.DeathMessageListener;
import net.asunacraft.glowiechat.managers.DataManager;

public class GlowieChatPlugin extends JavaPlugin {
    private static GlowieChatPlugin instance;

    private DataManager dataManager;
    private final Map<UUID, UUID> lastReply = new ConcurrentHashMap<>();

    @Override
    public void onEnable() {
        instance = this;
        getLogger().info("glowiechat has been enabled :)");

        saveDefaultConfig();
        dataManager = new DataManager(this);

        registerCommands();
        getServer().getPluginManager().registerEvents(new ChatListener(this), this);
        getServer().getPluginManager().registerEvents(new DeathMessageListener(this), this);
    }

    @Override
    public void onDisable() {
        if (dataManager != null) {
            dataManager.save();
            dataManager.close();
        }
        getLogger().info("glowiechat has been disabled :(");
    }

    private void registerCommands() {
        register("togglechat", new ToggleChatCommand(this));
        register("msg", new MsgCommand(this));
        register("reply", new ReplyCommand(this));
        register("toggledeathmessages", new ToggleDeathMessagesCommand(this));
        register("reloadgc", new ReloadCommand(this));
        register("announce", new AnnounceCommand());
    }

    private void register(String name, org.bukkit.command.CommandExecutor executor) {
        PluginCommand command = getCommand(name);
        if (command != null) {
            command.setExecutor(executor);
        }
    }

    public static GlowieChatPlugin getInstance() {
        return instance;
    }

    public DataManager getDataManager() {
        return dataManager;
    }

    public UUID getLastReply(UUID player) {
        return lastReply.get(player);
    }

    public void setLastReply(UUID player, UUID target) {
        lastReply.put(player, target);
    }
}
