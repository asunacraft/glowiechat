package net.asunacraft.glowiechat.commands;

import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import net.asunacraft.glowiechat.GlowieChatPlugin;
import net.asunacraft.glowiechat.managers.DataManager;

public class ToggleChatCommand implements CommandExecutor {
    private final GlowieChatPlugin plugin;

    public ToggleChatCommand(GlowieChatPlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player)) {
            sender.sendMessage(ChatColor.RED + "Only players can use this command.");
            return true;
        }

        Player player = (Player) sender;
        DataManager dataManager = plugin.getDataManager();
        boolean off = !dataManager.isChatOff(player.getUniqueId());

        dataManager.setChatOff(player.getUniqueId(), off);
        dataManager.save();

        if (off) {
            player.sendMessage(ChatColor.RED + "Chat is now off - you won't see or send chat messages.");
        } else {
            player.sendMessage(ChatColor.GREEN + "Chat is now on.");
        }
        return true;
    }
}
