package net.asunacraft.glowiechat.storage;

import java.io.File;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.UUID;

import net.asunacraft.glowiechat.GlowieChatPlugin;

public class SqlitePlayerDataStorage implements PlayerDataStorage {
    private final GlowieChatPlugin plugin;
    private Connection connection;

    public SqlitePlayerDataStorage(GlowieChatPlugin plugin) {
        this.plugin = plugin;

        try {
            Class.forName("org.sqlite.JDBC");
            File db = new File(plugin.getDataFolder(),
                    plugin.getConfig().getString("storage.sqlite.file", "data.db"));
            plugin.getDataFolder().mkdirs();
            connection = DriverManager.getConnection("jdbc:sqlite:" + db.getPath());
            connection.setAutoCommit(true);

            try (Statement statement = connection.createStatement()) {
                statement.executeUpdate("CREATE TABLE IF NOT EXISTS player_data (" +
                        "uuid TEXT PRIMARY KEY, " +
                        "chat_off INTEGER NOT NULL DEFAULT 0, " +
                        "death_messages_off INTEGER NOT NULL DEFAULT 0)");
            }
        } catch (Exception e) {
            plugin.getLogger().severe("failed to init SQLite storage: " + e.getMessage());
            connection = null;
        }
    }

    public boolean isAvailable() {
        return connection != null;
    }

    @Override
    public synchronized void setChatOff(UUID uuid, boolean off) {
        setFlag(uuid, "chat_off", off);
    }

    @Override
    public synchronized boolean isChatOff(UUID uuid) {
        return getFlag(uuid, "chat_off");
    }

    @Override
    public synchronized void setDeathMessagesOff(UUID uuid, boolean off) {
        setFlag(uuid, "death_messages_off", off);
    }

    @Override
    public synchronized boolean isDeathMessagesOff(UUID uuid) {
        return getFlag(uuid, "death_messages_off");
    }

    private void setFlag(UUID uuid, String column, boolean value) {
        boolean other = column.equals("chat_off")
                ? isDeathMessagesOff(uuid)
                : isChatOff(uuid);

        String sql = "INSERT OR REPLACE INTO player_data (uuid, chat_off, death_messages_off) VALUES (?, ?, ?)";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, uuid.toString());
            statement.setInt(2, column.equals("chat_off") ? (value ? 1 : 0) : (other ? 1 : 0));
            statement.setInt(3, column.equals("death_messages_off") ? (value ? 1 : 0) : (other ? 1 : 0));
            statement.executeUpdate();
        } catch (SQLException e) {
            plugin.getLogger().warning("failed to write SQLite data: " + e.getMessage());
        }
    }

    private boolean getFlag(UUID uuid, String column) {
        String sql = "SELECT " + column + " FROM player_data WHERE uuid = ?";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, uuid.toString());
            try (ResultSet result = statement.executeQuery()) {
                return result.next() && result.getInt(1) == 1;
            }
        } catch (SQLException e) {
            plugin.getLogger().warning("failed to read SQLite data: " + e.getMessage());
            return false;
        }
    }

    @Override
    public void save() {
    }

    @Override
    public synchronized void close() {
        if (connection != null) {
            try {
                connection.close();
            } catch (SQLException e) {
                plugin.getLogger().warning("failed to close SQLite connection: " + e.getMessage());
            }
            connection = null;
        }
    }
}
