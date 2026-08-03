package net.asunacraft.glowiechat.listeners;

import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.AsyncPlayerChatEvent;

import net.asunacraft.glowiechat.GlowieChatPlugin;
import net.asunacraft.glowiechat.managers.DataManager;

public class ChatListener implements Listener {
    private final GlowieChatPlugin plugin;

    public ChatListener(GlowieChatPlugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler(priority = EventPriority.LOWEST)
    public void onChat(AsyncPlayerChatEvent event) {
        DataManager dataManager = plugin.getDataManager();
        Player sender = event.getPlayer();

        if (dataManager.isChatOff(sender.getUniqueId())) {
            event.setCancelled(true);
            sender.sendMessage(ChatColor.RED + "Your chat is off - use /togglechat to turn it back on.");
            return;
        }

        String message = event.getMessage();
        
        if (message.endsWith("<")) {
            event.setMessage(ChatColor.GOLD + message);
        } else if (message.startsWith(">")) {
            event.setMessage(ChatColor.GREEN + message);
        }

        event.getRecipients().removeIf(player -> dataManager.isChatOff(player.getUniqueId()));
    }
}
