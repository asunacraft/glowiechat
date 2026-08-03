package net.asunacraft.glowiechat.commands;

import java.util.UUID;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import net.asunacraft.glowiechat.GlowieChatPlugin;

public class ReplyCommand implements CommandExecutor {
    private final GlowieChatPlugin plugin;

    public ReplyCommand(GlowieChatPlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player)) {
            sender.sendMessage(ChatColor.RED + "Only players can use this command.");
            return true;
        }

        Player player = (Player) sender;

        if (args.length < 1) {
            player.sendMessage(ChatColor.RED + "Usage: /reply <message>");
            return true;
        }

        UUID lastReply = plugin.getLastReply(player.getUniqueId());
        if (lastReply == null) {
            player.sendMessage(ChatColor.RED + "You have no one to reply to.");
            return true;
        }

        Player target = Bukkit.getPlayer(lastReply);
        if (target == null) {
            plugin.setLastReply(player.getUniqueId(), null);
            player.sendMessage(ChatColor.RED + "That player is no longer online.");
            return true;
        }

        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < args.length; i++) {
            if (i > 0) {
                sb.append(' ');
            }
            sb.append(args[i]);
        }

        MsgCommand.sendPrivateMessage(player, target, sb.toString());
        plugin.setLastReply(target.getUniqueId(), player.getUniqueId());
        return true;
    }
}
