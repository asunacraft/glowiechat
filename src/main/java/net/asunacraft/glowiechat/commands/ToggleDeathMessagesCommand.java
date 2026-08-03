package net.asunacraft.glowiechat.commands;

import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import net.asunacraft.glowiechat.GlowieChatPlugin;
import net.asunacraft.glowiechat.managers.DataManager;

public class ToggleDeathMessagesCommand implements CommandExecutor {
    private final GlowieChatPlugin plugin;

    public ToggleDeathMessagesCommand(GlowieChatPlugin plugin) {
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
        boolean off = !dataManager.isDeathMessagesOff(player.getUniqueId());

        dataManager.setDeathMessagesOff(player.getUniqueId(), off);
        dataManager.save();

        if (off) {
            player.sendMessage(ChatColor.RED + "Death messages are now hidden.");
        } else {
            player.sendMessage(ChatColor.GREEN + "Death messages are now shown.");
        }
        return true;
    }
}
