package net.asunacraft.glowiechat.commands;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import net.asunacraft.glowiechat.GlowieChatPlugin;

public class MsgCommand implements CommandExecutor {
    private final GlowieChatPlugin plugin;

    public MsgCommand(GlowieChatPlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player)) {
            sender.sendMessage(ChatColor.RED + "Only players can use this command.");
            return true;
        }

        if (args.length < 2) {
            sender.sendMessage(ChatColor.RED + "Usage: /msg <player> <message>");
            return true;
        }

        Player senderPlayer = (Player) sender;
        Player target = Bukkit.getPlayerExact(args[0]);
        if (target == null) {
            senderPlayer.sendMessage(ChatColor.RED + "Player '" + args[0] + "' is not online.");
            return true;
        }

        sendPrivateMessage(senderPlayer, target, join(args, 1));
        plugin.setLastReply(target.getUniqueId(), senderPlayer.getUniqueId());
        return true;
    }

    public static void sendPrivateMessage(Player sender, Player target, String message) {
        sender.sendMessage(ChatColor.GRAY + "[" + ChatColor.GOLD + "me" + ChatColor.GRAY + " -> " + ChatColor.YELLOW + target.getName() + ChatColor.GRAY + "] " + ChatColor.WHITE + message);
        target.sendMessage(ChatColor.GRAY + "[" + ChatColor.YELLOW + sender.getName() + ChatColor.GRAY + " -> " + ChatColor.GOLD + "me" + ChatColor.GRAY + "] " + ChatColor.WHITE + message);
    }

    private static String join(String[] args, int start) {
        StringBuilder sb = new StringBuilder();
        for (int i = start; i < args.length; i++) {
            if (i > start) {
                sb.append(' ');
            }
            sb.append(args[i]);
        }
        return sb.toString();
    }
}
