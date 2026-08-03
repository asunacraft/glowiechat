package net.asunacraft.glowiechat.listeners;

import org.bukkit.ChatColor;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageEvent.DamageCause;
import org.bukkit.event.entity.PlayerDeathEvent;

import net.asunacraft.glowiechat.GlowieChatPlugin;

public class DeathMessageListener implements Listener {
    private final GlowieChatPlugin plugin;

    public DeathMessageListener(GlowieChatPlugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler(priority = EventPriority.LOWEST)
    public void onDeath(PlayerDeathEvent event) {
        String message = event.getDeathMessage();
        if (message == null) {
            return;
        }

        event.setDeathMessage(null);

        Player victim = event.getEntity();
        String formatted = getMessage(message, victim);
        for (Player online : plugin.getServer().getOnlinePlayers()) {
            if (!plugin.getDataManager().isDeathMessagesOff(online.getUniqueId())) {
                online.sendMessage(formatted);
            }
        }
    }

    private String getMessage(String message, Player victim) {
        FileConfiguration config = plugin.getConfig();
        Player killer = victim.getKiller();
        DamageCause cause = victim.getLastDamageCause() != null
                ? victim.getLastDamageCause().getCause()
                : null;
    
        String key = null;
        if (killer != null && config.contains("death-messages.custom.pvp")) {
            key = "pvp";
        } else if (cause != null && config.contains("death-messages.custom." + cause.name().toLowerCase())) {
            key = cause.name().toLowerCase();
        }
    
        plugin.getLogger().info("[DEBUG] key=" + key + " cause=" + cause + " killer=" + killer);
    
        if (key != null) {
            String custom = config.getString("death-messages.custom." + key);
            plugin.getLogger().info("[DEBUG] raw custom string=" + custom);
            if (custom != null && !custom.isEmpty()) {
                String killerName = killer != null ? killer.getName() : "";
                String result = ChatColor.translateAlternateColorCodes('&', custom)
                        .replace("{victim}", victim.getName())
                        .replace("{killer}", killerName);
                plugin.getLogger().info("[DEBUG] final formatted=" + result);
                return result;
            }
        }
    
        plugin.getLogger().info("[DEBUG] falling back to vanilla message logic");
        int index = message.indexOf(victim.getName());
        String name = victim.getName();
        if (index < 0) {
            index = message.indexOf(' ');
            if (index <= 0) {
                return ChatColor.RED + message;
            }
            name = message.substring(0, index);
            index = 0;
        }

        String before = message.substring(0, index);
        String after = message.substring(index + name.length());

        return ChatColor.RED + before + ChatColor.RED + name + ChatColor.BLUE + after;
    }
}
