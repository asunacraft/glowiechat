package net.asunacraft.glowiechat.storage;

import java.util.UUID;

public interface PlayerDataStorage {
    void setChatOff(UUID uuid, boolean off);
    boolean isChatOff(UUID uuid);
    void setDeathMessagesOff(UUID uuid, boolean off);
    boolean isDeathMessagesOff(UUID uuid);
    void save();
    void close();
}
